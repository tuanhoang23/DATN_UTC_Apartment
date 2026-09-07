package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.Enum.UserStatus;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.ResidentMapper;
import com.utc.smartapartment.mapper.UserMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iHouseholdMemberService;
import com.utc.smartapartment.service.iHouseholdService;
import com.utc.smartapartment.service.iResidentService;
import com.utc.smartapartment.service.iUserService;
import org.springframework.transaction.annotation.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class ResidentServiceImpl implements iResidentService {
    ResidentRepository residentRepository;
    ResidentMapper residentMapper;
    UserRepository userRepository;
    HouseholdRepository householdRepository;
    iUserService userService;
    UserMapper userMapper;
    ApartmentRepository apartmentRepository;
    iHouseholdService houseHoldService;
    iHouseholdMemberService householdMemberService;
    HouseholdMemberRepository householdMemberRepository;

    @Override
    public List<ResidentDTO> findAll() {
        return residentRepository.findAll().stream().map(residentMapper::toDto).toList();
    }

    @Override
    public Optional<ResidentDTO> findById(Long id) {
        return residentRepository.findById(id).map(residentMapper::toDto);
    }

    @Override
    public List<Resident> findByApartmentId(Long apartmentId) {
        return residentRepository.findByApartmentId(apartmentId);
    }

    @Override
    public Optional<Resident> findByUserId(Long userId) {
        return residentRepository.findByUserId(userId);
    }

    @Override
    public Optional<Resident> findByCitizenId(String citizenId) {
        return residentRepository.findByCitizenId(citizenId);
    }

    @Override
    public boolean existsByCitizenId(String citizenId) {
        return residentRepository.existsByCitizenId(citizenId);
    }

    @Override
    public List<Resident> findByStatus(String status) {
        return residentRepository.findByStatus(status);
    }

    @Override
    @Transactional
    public ResidentDTO save(ResidentDTO resident) throws BadRequestException {

        if(resident == null){
            throw new IllegalArgumentException("không được để trống thông tin cư dân");
        }
        Resident residentSave = residentMapper.toEntity(resident);

        if(resident.getUserId() != null){
            Users user = userRepository.findById(resident.getUserId()).orElseThrow(
                    () ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy tài khoản: " + resident.getUserId()
                            )
            );
            residentSave.setUser(user);
        }else {

            UserDTO userDto = new UserDTO();
            userDto.setEmail(resident.getEmail());
            userDto.setFullName(resident.getFullName());
            userDto.setPassword("123456");
            userDto.setPhone(resident.getPhone());
            userDto.setRoleId(Long.valueOf(3));
            userDto.setUsername(resident.getEmail());

            UserDTO userCreated = userService.add(userDto);

            Users user = userRepository.findByUsername(userCreated.getUsername())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy user vừa tạo"
                            )
                    );

            residentSave.setUser(user);

        }

        Apartment apartment = apartmentRepository.findById(resident.getApartmentId()).orElseThrow(
                () ->
                        new ResourceNotFoundException(
                                "Không tìm thấy căn hộ: " + resident.getApartmentId()
                        )
        );

        apartment.setStatus(ApartmentStatus.OCCUPIED);
        residentSave.setApartment(apartment);
        residentSave.setMoveInDate(LocalDate.now());
        resident.setStatus(ResidentStatus.ACTIVE);


        Resident savedResident =
                residentRepository.save(residentSave);

                return residentMapper.toDto(savedResident);
    }

    @Override
    @Transactional
    public ResidentDTO deleteById(Long id) {

        Resident resident = residentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy cư dân: " + id
                        )
                );

        HouseholdMember householdMember =
                householdMemberService.findByResidentId(resident.getId());

        if (householdMember != null) {

            Household household = householdMember.getHousehold();
            Long householdId = household.getId();


            if (Boolean.TRUE.equals(householdMember.getIsHead())) {

                List<HouseholdMember> members =
                        householdMemberService.findByHouseholdId(householdId);


                HouseholdMember newHeadMember = members.stream()
                        .filter(member ->
                                !member.getResident().getId()
                                        .equals(resident.getId())
                        )
                        .findFirst()
                        .orElse(null);

                if (newHeadMember != null) {

                    household.setHeadResident(
                            newHeadMember.getResident()
                    );

                    newHeadMember.setIsHead(true);

                    householdRepository.save(household);
                    householdMemberRepository.save(newHeadMember);
                }
            }

            householdMemberService.deleteById(
                    householdMember.getId()
            );


            int quantityOfMember =
                    houseHoldService.checkNumberOfMembers(householdId);

            if (quantityOfMember == 0) {
                houseHoldService.deleteById(householdId);
            }
        }

        Users user = resident.getUser();

        if (user != null) {
            user.setStatus(UserStatus.INACTIVE);
            userRepository.save(user);
        }


        resident.setStatus(ResidentStatus.INACTIVE);
        resident.setMoveOutDate(LocalDate.now());

        houseHoldService.reduceMember(householdMember.getHousehold().getId());

        residentRepository.save(resident);

        return residentMapper.toDto(resident);
    }

    @Override
    public ResidentDTO updateResident(Long id, ResidentDTO resident) {
        Resident residentUpdate = residentRepository.findById(id) .orElseThrow(() ->
                new ResourceNotFoundException(
                        "Không tìm thấy cư dân: " + id
                )
        );
        if(!Objects.equals(resident.getUserId(),residentUpdate.getUser().getId())){
            Users user = userRepository.findById(resident.getUserId()).orElseThrow(
                    () ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy tài khoản: " + resident.getUserId()
                            )
            );

            residentUpdate.setUser(user);

        }
        if(!Objects.equals(resident.getApartmentId(),residentUpdate.getApartment().getId())){
            Apartment apartment = apartmentRepository.findById(resident.getApartmentId()).orElseThrow(
                    () ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy căn hộ: " + resident.getApartmentId()
                            )
            );

            residentUpdate.setApartment(apartment);
        }

        residentMapper.updateToResidentEntity(residentUpdate,resident);
        residentRepository.save(residentUpdate);

        return residentMapper.toDto(residentUpdate);
    }

    @Override
    @Transactional
    public ResidentDTO save(Long apartmentId, ResidentDTO residentDto) throws BadRequestException {
        Apartment apartment = apartmentRepository
                .findById(apartmentId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Không tìm thấy căn hộ: " + apartmentId
                        )
                );
        if (residentDto == null) {
            throw new IllegalArgumentException(
                    "Thông tin cư dân không được để trống"
            );
        }
        Resident resident = residentMapper.toEntity(residentDto);
        if (residentDto.getUserId() != null) {

            Users user = userRepository
                    .findById(residentDto.getUserId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException(
                                    "Không tìm thấy tài khoản: "
                                            + residentDto.getUserId()
                            )
                    );

            resident.setUser(user);

        } else {

            UserDTO userDto = new UserDTO();

            userDto.setUsername(residentDto.getEmail());
            userDto.setEmail(residentDto.getEmail());
            userDto.setFullName(residentDto.getFullName());
            userDto.setPhone(residentDto.getPhone());
            userDto.setPassword("123456");
            userDto.setRoleId(3L);

            UserDTO createdUser = userService.add(userDto);
            Users user =userMapper.toEntity(createdUser);

            resident.setUser(user);
        }

        resident.setApartment(apartment);
        resident.setMoveInDate(LocalDate.now());
        resident.setStatus(ResidentStatus.ACTIVE);
        apartment.setStatus(ApartmentStatus.OCCUPIED);

        Resident savedResident = residentRepository.save(resident);

        houseHoldService.addResidentToHousehold(apartmentId,savedResident);

        return residentMapper.toDto(savedResident);
    }
}
