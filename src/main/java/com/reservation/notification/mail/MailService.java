package com.reservation.notification.mail;

import com.reservation.notification.dto.ReservationEventDto;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public void sendEmailCreate(ReservationEventDto reservationEventDto) {
        String subject = reservationEventDto.concertName() + " 예약 알림";

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom("mailyeongb@gmail.com");
            helper.setTo(reservationEventDto.email());
            helper.setSubject(subject);

            String htmlContent = createReservationEmailTemplate(reservationEventDto);
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new RuntimeException("메일 발송 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    public void sendEmailCancel(ReservationEventDto reservationEventDto) {
        String subject = reservationEventDto.concertName() + " 예약 취소 안내";

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom("mailyeongb@gmail.com");
            helper.setTo(reservationEventDto.email());
            helper.setSubject(subject);

            String htmlContent = createCancellationEmailTemplate(reservationEventDto);
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new RuntimeException("취소 메일 발송 중 오류가 발생했습니다: " + e.getMessage());
        }
    }


    private String createReservationEmailTemplate(ReservationEventDto dto) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 (E) HH:mm");
        String formattedDate = dto.concertDate().format(dateFormatter);

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>콘서트 예약 확인</title>
            </head>
            <body style="margin: 0; padding: 0; background-color: #f4f4f4; font-family: Arial, sans-serif;">
                <table style="width: 100%%; max-width: 600px; margin: 0 auto; background-color: #ffffff;">
                    <!-- 헤더 -->
                    <tr>
                        <td style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 40px 20px; text-align: center;">
                            <h1 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: bold;">🎵 예약 완료</h1>
                            <p style="color: #ffffff; margin: 10px 0 0 0; font-size: 16px; opacity: 0.9;">콘서트 예약이 성공적으로 완료되었습니다!</p>
                        </td>
                    </tr>
                    
                    <!-- 콘텐츠 -->
                    <tr>
                        <td style="padding: 40px 30px;">
                            <div style="text-align: center; margin-bottom: 30px;">
                                <h2 style="color: #333333; margin: 0; font-size: 24px;">%s</h2>
                                <p style="color: #666666; margin: 10px 0 0 0; font-size: 14px;">예약번호: #%d</p>
                            </div>
                            
                            <!-- 예약 정보 카드 -->
                            <div style="background-color: #f8f9fa; border-radius: 12px; padding: 25px; margin-bottom: 30px; border-left: 4px solid #667eea;">
                                <h3 style="color: #333333; margin: 0 0 20px 0; font-size: 18px;">📋 예약 정보</h3>
                                
                                <table style="width: 100%%; border-collapse: collapse;">
                                    <tr>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #e9ecef; width: 30%%;">
                                            <strong style="color: #495057;">🎤 콘서트명</strong>
                                        </td>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #e9ecef; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #e9ecef;">
                                            <strong style="color: #495057;">📅 공연 일시</strong>
                                        </td>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #e9ecef; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #e9ecef;">
                                            <strong style="color: #495057;">🎫 좌석 번호</strong>
                                        </td>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #e9ecef; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 12px 0;">
                                            <strong style="color: #495057;">📧 예약자 이메일</strong>
                                        </td>
                                        <td style="padding: 12px 0; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            
                            <!-- 안내 메시지 -->
                            <div style="background-color: #e3f2fd; border-radius: 8px; padding: 20px; margin-bottom: 30px;">
                                <h4 style="color: #1976d2; margin: 0 0 10px 0; font-size: 16px;">📢 중요 안내사항</h4>
                                <ul style="color: #333333; margin: 0; padding-left: 20px; line-height: 1.6;">
                                    <li>공연 시작 30분 전까지 입장해주세요.</li>
                                    <li>신분증을 반드시 지참해주세요.</li>
                                    <li>이 이메일이 입장권 역할을 합니다.</li>
                                    <li>예약 변경 및 취소는 고객센터로 문의해주세요.</li>
                                </ul>
                            </div>
                            
                            <!-- 버튼 -->
                            <div style="text-align: center; margin: 30px 0;">
                                <a href="#" style="display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: #ffffff; text-decoration: none; padding: 15px 30px; border-radius: 25px; font-weight: bold; font-size: 16px;">예약 상세보기</a>
                            </div>
                        </td>
                    </tr>
                    
                    <!-- 푸터 -->
                    <tr>
                        <td style="background-color: #f8f9fa; padding: 30px; text-align: center; border-top: 1px solid #e9ecef;">
                            <p style="color: #6c757d; margin: 0; font-size: 14px; line-height: 1.5;">
                                문의사항이 있으시면 고객센터로 연락해주세요.<br>
                                📞 1588-0000 | 📧 support@concert.com
                            </p>
                            <p style="color: #adb5bd; margin: 15px 0 0 0; font-size: 12px;">
                                © 2024 Concert Booking Service. All rights reserved.
                            </p>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(
                dto.concertName(),
                dto.reservationId(),
                dto.concertName(),
                formattedDate,
                dto.seatNumber(),
                dto.email()
        );
    }

    private String createCancellationEmailTemplate(ReservationEventDto dto) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 (E) HH:mm");
        DateTimeFormatter cancelTimeFormatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH:mm");
        String formattedDate = dto.concertDate().format(dateFormatter);
        String cancelTime = dto.timestamp().format(cancelTimeFormatter);

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>콘서트 예약 취소</title>
            </head>
            <body style="margin: 0; padding: 0; background-color: #f4f4f4; font-family: Arial, sans-serif;">
                <table style="width: 100%%; max-width: 600px; margin: 0 auto; background-color: #ffffff;">
                    <!-- 헤더 -->
                    <tr>
                        <td style="background: linear-gradient(135deg, #ff6b6b 0%%, #ee5a24 100%%); padding: 40px 20px; text-align: center;">
                            <h1 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: bold;">🚫 예약 취소</h1>
                            <p style="color: #ffffff; margin: 10px 0 0 0; font-size: 16px; opacity: 0.9;">콘서트 예약이 취소되었습니다.</p>
                        </td>
                    </tr>
                    
                    <!-- 콘텐츠 -->
                    <tr>
                        <td style="padding: 40px 30px;">
                            <div style="text-align: center; margin-bottom: 30px;">
                                <h2 style="color: #333333; margin: 0; font-size: 24px;">%s</h2>
                                <p style="color: #666666; margin: 10px 0 0 0; font-size: 14px;">취소된 예약번호: #%d</p>
                                <p style="color: #e74c3c; margin: 5px 0 0 0; font-size: 14px; font-weight: bold;">취소 처리 시간: %s</p>
                            </div>
                            
                            <!-- 취소된 예약 정보 카드 -->
                            <div style="background-color: #ffeaea; border-radius: 12px; padding: 25px; margin-bottom: 30px; border-left: 4px solid #e74c3c;">
                                <h3 style="color: #333333; margin: 0 0 20px 0; font-size: 18px;">📋 취소된 예약 정보</h3>
                                
                                <table style="width: 100%%; border-collapse: collapse;">
                                    <tr>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #f5c6cb; width: 30%%;">
                                            <strong style="color: #495057;">🎤 콘서트명</strong>
                                        </td>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #f5c6cb; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #f5c6cb;">
                                            <strong style="color: #495057;">📅 공연 일시</strong>
                                        </td>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #f5c6cb; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #f5c6cb;">
                                            <strong style="color: #495057;">🎫 좌석 번호</strong>
                                        </td>
                                        <td style="padding: 12px 0; border-bottom: 1px solid #f5c6cb; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 12px 0;">
                                            <strong style="color: #495057;">📧 예약자 이메일</strong>
                                        </td>
                                        <td style="padding: 12px 0; color: #333333;">
                                            %s
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            
                            <!-- 환불 정보 -->
                            <div style="background-color: #d1ecf1; border-radius: 8px; padding: 20px; margin-bottom: 30px;">
                                <h4 style="color: #0c5460; margin: 0 0 15px 0; font-size: 16px;">💰 환불 안내</h4>
                                <div style="color: #333333; line-height: 1.6;">
                                    <p style="margin: 0 0 10px 0;">✅ <strong>환불 처리 상태:</strong> 처리 중</p>
                                    <p style="margin: 0 0 10px 0;">⏰ <strong>환불 완료 예정:</strong> 3~5영업일 소요</p>
                                    <p style="margin: 0 0 10px 0;">💳 <strong>환불 방법:</strong> 결제한 카드로 자동 환불</p>
                                    <p style="margin: 0;">📞 <strong>문의:</strong> 환불 관련 문의는 고객센터로 연락해주세요.</p>
                                </div>
                            </div>
                            
                            <!-- 취소 안내 메시지 -->
                            <div style="background-color: #fff3cd; border-radius: 8px; padding: 20px; margin-bottom: 30px;">
                                <h4 style="color: #856404; margin: 0 0 10px 0; font-size: 16px;">⚠️ 취소 관련 안내사항</h4>
                                <ul style="color: #333333; margin: 0; padding-left: 20px; line-height: 1.6;">
                                    <li>취소된 예약은 복구할 수 없습니다.</li>
                                    <li>같은 좌석을 다시 예약하려면 새로 예약해주세요.</li>
                                    <li>환불은 결제 수단에 따라 처리 기간이 다를 수 있습니다.</li>
                                    <li>환불 관련 문의는 고객센터로 연락해주세요.</li>
                                </ul>
                            </div>
                            
                            <!-- 버튼 그룹 -->
                            <div style="text-align: center; margin: 30px 0;">
                                <a href="#" style="display: inline-block; background: linear-gradient(135deg, #28a745 0%%, #20c997 100%%); color: #ffffff; text-decoration: none; padding: 15px 25px; border-radius: 25px; font-weight: bold; font-size: 14px; margin: 0 10px 10px 0;">다른 콘서트 보기</a>
                                <a href="#" style="display: inline-block; background: linear-gradient(135deg, #6c757d 0%%, #495057 100%%); color: #ffffff; text-decoration: none; padding: 15px 25px; border-radius: 25px; font-weight: bold; font-size: 14px; margin: 0 10px 10px 0;">고객센터 문의</a>
                            </div>
                            
                            <!-- 위로 메시지 -->
                            <div style="text-align: center; background-color: #f8f9fa; border-radius: 8px; padding: 20px; margin-top: 30px;">
                                <p style="color: #6c757d; margin: 0; font-size: 16px; line-height: 1.5;">
                                    아쉽지만 다음에 더 좋은 공연으로 만나뵙겠습니다! 🎵<br>
                                    <span style="color: #28a745; font-weight: bold;">언제든 다시 찾아주세요.</span>
                                </p>
                            </div>
                        </td>
                    </tr>
                    
                    <!-- 푸터 -->
                    <tr>
                        <td style="background-color: #f8f9fa; padding: 30px; text-align: center; border-top: 1px solid #e9ecef;">
                            <p style="color: #6c757d; margin: 0; font-size: 14px; line-height: 1.5;">
                                환불 및 취소 관련 문의사항이 있으시면 고객센터로 연락해주세요.<br>
                                📞 1588-0000 | 📧 support@concert.com
                            </p>
                            <p style="color: #adb5bd; margin: 15px 0 0 0; font-size: 12px;">
                                © 2024 Concert Booking Service. All rights reserved.
                            </p>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(
                dto.concertName(),
                dto.reservationId(),
                cancelTime,
                dto.concertName(),
                formattedDate,
                dto.seatNumber(),
                dto.email()
        );
    }

}
