package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.service.iEmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMailMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class EmailService implements iEmailService {

    JavaMailSender javaMailSender;

    @NonFinal
    @Value("${spring.mail.username}")
    protected String emailFrom;

    @Async("sendEmailExcutor")
    @Override
    public void sendAccountCreatedEmail(String emailTo, String username, String password,String fullName) {
        MimeMessage message = javaMailSender.createMimeMessage();
        try{
            MimeMessageHelper helper = new MimeMessageHelper(message,true,"UTF-8");
            helper.setFrom(emailFrom);
            helper.setTo(emailTo);
            helper.setSubject(
                    "Chúc mừng bạn đã được tạo tài khoản SmartApartment"
            );

            String content = """
                    <html>
                    
                                          <body>
                                              <h2>🎉 Chúc mừng Anh/Chị %s !</h2>
                    
                                              <p>
                                                  Tài khoản <b>SmartApartment</b> của bạn
                                                  đã được tạo thành công.
                                                  Chúc bạn và gia đình có những khoảnh khắc yêu thương bên tổ ấm mới 
                                              </p>
                    
                                              <h3>Thông tin đăng nhập:</h3>
                    
                                              <p>
                                                  <b>Username:</b> %s
                                              </p>
                    
                                              <p>
                                                  <b>Password:</b> %s
                                              </p>
                    
                                              <p>
                                                  Vui lòng đăng nhập và thay đổi mật khẩu
                                                  sau lần đăng nhập đầu tiên.
                                              </p>
                    
                                              <p>
                                                  Trân trọng,<br>
                                                  <b>SmartApartment</b>
                                              </p>
                                          </body>
                    </html>
                """.formatted(fullName,username,password);

            helper.setText(content, true);
            javaMailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Không thể gửi email đến: " + emailTo,
                    e
            );
        }

    }
}
