package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.Enum.UseStatus;
import com.utc.smartapartment.Enum.UserStatus;
import com.utc.smartapartment.dto.HouseholdDTO;
import com.utc.smartapartment.dto.Projection.ResidentProjection;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.dto.request.AddOwnerDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.HouseholdMapper;
import com.utc.smartapartment.mapper.ResidentMapper;
import com.utc.smartapartment.mapper.UserMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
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
    ApartmentOwnerRepository apartmentOwnerRepository;
    private final HouseholdMapper householdMapper;

    @Override
    public List<ResidentDTO> findAll() {
        return residentRepository.findAllByStatus().stream().map(residentMapper::toDto).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SECURITY')")
    @Override
    public Page<ResidentDTO> getAllResidents(
            String keyword,
            String status,
            String residenceType,
            Pageable pageable) {

        return residentRepository.findAllCustomResidentInfo(
                keyword,
                status,
                residenceType,
                pageable
        ).map(residentMapper::toDtoPr);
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

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @Transactional
    public ResidentDTO save(ResidentDTO resident) throws BadRequestException {

        if(resident == null){
            throw new IllegalArgumentException("không được để trống thông tin cư dân");
        }

        if (resident.getCitizenId() != null && residentRepository.existsByCitizenId(resident.getCitizenId())) {
            throw new BadRequestException("Số CCCD/CMND đã tồn tại: " + resident.getCitizenId());
        }

        Resident residentSave = residentMapper.toEntity(resident);

        residentSave.setStatus(ResidentStatus.ACTIVE);
        if (residentSave.getMoveInDate() == null) {
            residentSave.setMoveInDate(LocalDate.now());
        }

        Users user = null;
        if (resident.getEmail() != null && !resident.getEmail().isBlank()) {
            String email = resident.getEmail().trim();
            Optional<Users> existingUser = userRepository.findByUsername(email);
            if (existingUser.isPresent()) {
                user = existingUser.get();
            } else {
                UserDTO userDto = new UserDTO();
                userDto.setUsername(email);
                userDto.setEmail(email);
                userDto.setFullName(resident.getFullName());
                userDto.setPhone(resident.getPhone());
                userDto.setPassword("123456");
                userDto.setRoleId(3L);

                UserDTO createdUser = userService.add(userDto);
                user = userRepository.findById(createdUser.getId()).orElse(null);
            }
        }

        residentSave.setUser(user);

        Resident savedResident = residentRepository.save(residentSave);

        return residentMapper.toDto(savedResident);
    }

    @PreAuthorize("hasRole('ADMIN')")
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
                if (resident.getApartment() != null) {
                    Apartment apt = resident.getApartment();
                    Optional<ApartmentOwner> activeOwner = apartmentOwnerRepository.findByApartmentIdAndStatus(apt.getId(), UseStatus.ACTIVE);
                    if (activeOwner.isPresent()) {
                        apt.setStatus(ApartmentStatus.OWNER_NOT_OCCUPIED);
                    } else {
                        apt.setStatus(ApartmentStatus.AVAILABLE);
                    }
                    apartmentRepository.save(apt);
                }
            }else {
                houseHoldService.reduceMember(household.getId());
            }
        }

        Users user = resident.getUser();

        if (user != null) {
            user.setStatus(UserStatus.INACTIVE);
            userRepository.save(user);
        }


        resident.setStatus(ResidentStatus.INACTIVE);
        resident.setApartment(null);
        resident.setMoveOutDate(LocalDate.now());



        residentRepository.save(resident);

        return residentMapper.toDto(resident);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ResidentDTO updateResident(Long id, ResidentDTO resident) {
        Resident residentUpdate = residentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy cư dân: " + id
                        )
                );

        if (resident.getUserId() != null
                && (residentUpdate.getUser() == null
                || !Objects.equals(
                resident.getUserId(),
                residentUpdate.getUser().getId()
        ))) {

            Users user = userRepository.findById(resident.getUserId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy tài khoản: "
                                            + resident.getUserId()
                            )
                    );

            residentUpdate.setUser(user);
        }

        if (resident.getApartmentId() != null
                && (residentUpdate.getApartment() == null
                || !Objects.equals(
                resident.getApartmentId(),
                residentUpdate.getApartment().getId()
        ))) {

            Apartment apartment = apartmentRepository
                    .findById(resident.getApartmentId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy căn hộ: "
                                            + resident.getApartmentId()
                            )
                    );

            residentUpdate.setApartment(apartment);
        }

        residentMapper.updateToResidentEntity(residentUpdate, resident);
        residentRepository.save(residentUpdate);

        return residentMapper.toDto(residentUpdate);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @Transactional
    public ResidentDTO addToApartment(Long apartmentId, ResidentDTO residentDto) throws BadRequestException {

        Optional<Household> check = householdRepository.findByApartmentId(apartmentId);
//
//        if(check.isPresent()){
//            throw new BadRequestException("căn hộ đã có người ở");
//        }

        Apartment apartment = apartmentRepository
                .findById(apartmentId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Không tìm thấy căn hộ: " + apartmentId
                        )
                );

        Resident resident = residentRepository.findById(residentDto.getId())
                .orElseThrow(
                () -> new ResourceNotFoundException(
                        "Không tìm thấy cư dân: " + residentDto.getId()
                )
        );



        if (residentDto == null) {
            throw new IllegalArgumentException(
                    "Thông tin cư dân không được để trống"
            );
        }


        if (resident.getUser() != null) {

            Users user = userRepository
                    .findById(resident.getUser().getId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException(
                                    "Không tìm thấy tài khoản: "
                                            + residentDto.getUserId()
                            )
                    );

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

        Household household = check.orElse(null);
        resident.setHousehold(household);

        ApartmentOwner owner = apartmentOwnerRepository
                .findByApartmentIdAndStatus(
                        apartmentId,
                        UseStatus.ACTIVE
                )
                .orElse(null);

        if (owner != null
                && owner.getResident() != null
                && owner.getResident().getId().equals(resident.getId())) {

            // Chính chủ sở hữu được thêm vào căn hộ
            apartment.setStatus(ApartmentStatus.OWNER_OCCUPIED);

        } else if (apartment.getStatus() == ApartmentStatus.OWNER_OCCUPIED) {

            // Căn hộ đã có chủ sở hữu đang ở
            // Thêm thành viên khác thì giữ nguyên trạng thái
            apartment.setStatus(ApartmentStatus.OWNER_OCCUPIED);

        } else {

            // Có chủ sở hữu nhưng người được thêm không phải chủ sở hữu, hoặc căn hộ chưa có chủ tư nhân mà có khách thuê
            apartment.setStatus(ApartmentStatus.RENTED);

        }
        apartmentRepository.save(apartment);

        Resident savedResident = residentRepository.save(resident);


        HouseholdDTO sethousehold = houseHoldService.addResidentToHousehold(apartmentId,savedResident);

        savedResident.setHousehold(householdMapper.toEntity(sethousehold));

//        AddOwnerDTO addOwnerDTO = new AddOwnerDTO();
//        addOwnerDTO.setResidentId(savedResident.getId());

//        apartmentOwnerService.addOwnerToApartment(addOwnerDTO,apartment.getId());

        // thêm relationship thì thêm vào householdmenber

        return residentMapper.toDto(savedResident);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void changeStatus(Long residentId) {
        Resident resident = residentRepository.findById(residentId)  .orElseThrow(
                () -> new ResourceNotFoundException(
                        "Không tìm thấy cư dân: " + residentId
                )
        );

        resident.setStatus(ResidentStatus.ACTIVE);

        Users user = resident.getUser();
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);


        residentRepository.save(resident);
    }

    @Override
    public List<ResidentDTO> getActiveMembersByApartmentId(Long apartmentId) {
        return residentRepository.findActiveMembersByApartmentId(apartmentId)
                .stream()
                .map(residentMapper::toDtoPr)
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    @Override
    public ResidentDTO getCurrentResident() {
        Users currentUser = userService.getCurrentUser();
        Resident resident = residentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản chưa được liên kết với hồ sơ cư dân"));
        return residentMapper.toDto(resident);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public ResidentDTO removeResidentFromApartment(Long apartmentId, Long residentId) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân: " + residentId));

        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy căn hộ: " + apartmentId));

        HouseholdMember householdMember = householdMemberService.findByResidentId(resident.getId());
        Household household = null;
        if (householdMember != null && householdMember.getHousehold() != null
                && householdMember.getHousehold().getApartment() != null
                && householdMember.getHousehold().getApartment().getId().equals(apartmentId)) {
            household = householdMember.getHousehold();
        } else {
            household = householdRepository.findByApartmentId(apartmentId).orElse(null);
            if (household != null) {
                householdMember = householdMemberRepository
                        .findByHouseholdIdAndResidentId(household.getId(), resident.getId())
                        .orElse(null);
            }
        }

        if (householdMember != null && household != null) {
            Long householdId = household.getId();

            if (Boolean.TRUE.equals(householdMember.getIsHead())) {
                List<HouseholdMember> members = householdMemberService.findByHouseholdId(householdId);
                HouseholdMember newHeadMember = members.stream()
                        .filter(member -> !member.getResident().getId().equals(resident.getId()))
                        .findFirst()
                        .orElse(null);

                if (newHeadMember != null) {
                    household.setHeadResident(newHeadMember.getResident());
                    newHeadMember.setIsHead(true);
                    householdRepository.save(household);
                    householdMemberRepository.save(newHeadMember);
                }
            }

            householdMemberService.deleteById(householdMember.getId());
            householdMemberRepository.flush();

            final Long deletedMemberId = householdMember.getId();
            List<HouseholdMember> remainingMembers = householdMemberRepository.findByHouseholdId(householdId)
                    .stream()
                    .filter(member -> !member.getId().equals(deletedMemberId))
                    .toList();

            if (remainingMembers.isEmpty()) {
                houseHoldService.deleteById(householdId);
                Optional<ApartmentOwner> activeOwner = apartmentOwnerRepository.findByApartmentIdAndStatus(apartmentId, UseStatus.ACTIVE);
                if (activeOwner.isPresent()) {
                    apartment.setStatus(ApartmentStatus.OWNER_NOT_OCCUPIED);
                } else {
                    apartment.setStatus(ApartmentStatus.AVAILABLE);
                }
                apartmentRepository.save(apartment);
            } else {
                household.setNumberOfMembers(remainingMembers.size());
                householdRepository.save(household);
            }
        } else {
            // Trường hợp không tìm thấy householdMember nhưng căn hộ thực tế không còn ai ở
            Optional<Household> existingHousehold = householdRepository.findByApartmentId(apartmentId);
            if (existingHousehold.isEmpty() || householdMemberRepository.findByHouseholdId(existingHousehold.get().getId()).isEmpty()) {
                Optional<ApartmentOwner> activeOwner = apartmentOwnerRepository.findByApartmentIdAndStatus(apartmentId, UseStatus.ACTIVE);
                if (activeOwner.isPresent()) {
                    apartment.setStatus(ApartmentStatus.OWNER_NOT_OCCUPIED);
                } else {
                    apartment.setStatus(ApartmentStatus.AVAILABLE);
                }
                apartmentRepository.save(apartment);
            }
        }

        if (resident.getApartment() != null && resident.getApartment().getId().equals(apartmentId)) {
            resident.setApartment(null);
        }
        resident.setMoveOutDate(LocalDate.now());
        residentRepository.save(resident);

        return residentMapper.toDto(resident);
    }
}
