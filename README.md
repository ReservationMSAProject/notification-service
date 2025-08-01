# 📢 Notification Service

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.java.com)
[![Gradle](https://img.shields.io/badge/Gradle-8.8-yellow.svg)](https://gradle.org)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 🚀 프로젝트 소개

**Notification Service**는 예약 시스템의 핵심 알림 허브입니다. Apache Kafka를 통해 예약 생성, 변경, 취소와 같은 다양한 도메인 이벤트를 구독하고, 사용자에게 이메일을 통해 실시간으로 관련 정보를 전달하는 역할을 담당합니다. Spring Cloud 환경에 완벽하게 통합되어 설정 관리 및 서비스 검색 기능을 활용합니다.

### ✨ 주요 기능

- **이벤트 기반 알림**: Kafka를 통해 비동기적으로 예약 이벤트를 수신하고 처리합니다.
- **이메일 알림**: Spring Mail Sender를 사용하여 사용자에게 예약 확정, 취소 등의 이메일을 발송합니다.
- **중앙화된 설정 관리**: Spring Cloud Config를 사용하여 외부에서 설정을 관리합니다.
- **서비스 디스커버리**: Spring Cloud Eureka에 서비스를 등록하여 MSA 환경에서 쉽게 검색하고 통신할 수 있습니다.
- **상태 모니터링**: Spring Boot Actuator를 통해 서비스의 상태를 실시간으로 모니터링합니다.

---

## 🛠️ 기술 스택 및 의존성

| 구분 | 기술 | 버전 |
| --- | --- | --- |
| **언어** | Java | 17 |
| **프레임워크** | Spring Boot | 3.5.4 |
| **빌드 도구** | Gradle | 8.8 |
| **메시징 큐** | Apache Kafka | - |
| **주요 의존성** | Spring Web | - |
| | Spring for Apache Kafka | - |
| | Spring Boot Mail | - |
| | Spring Cloud Config Client | - |
| | Spring Cloud Eureka Client | - |
| | Lombok | - |

---

## 📂 프로젝트 구조

```
src
└── main
    ├── java
    │   └── com/reservation/notification
    │       ├── config               # Kafka Consumer 설정
    │       ├── controller           # Kafka 이벤트 리스너 (컨트롤러)
    │       ├── dto                  # 데이터 전송 객체 (이벤트 DTO)
    │       ├── mail                 # 이메일 발송 서비스
    │       └── service              # 이벤트 처리 비즈니스 로직
    └── resources
        ├── application.yaml         # Spring Boot 기본 설정
        └── templates                # (이메일 템플릿 위치 - 필요시 추가)
```

- **`config/KafkaConsumerConfig.java`**: Kafka Consumer 관련 설정을 정의합니다. (역직렬화, 그룹 ID 등)
- **`controller/KafkaEventController.java`**: `@KafkaListener`를 사용하여 특정 토픽의 이벤트를 수신하는 엔드포인트입니다.
- **`dto/ReservationEventDto.java`**: Kafka를 통해 주고받는 예약 이벤트의 데이터 구조입니다.
- **`mail/MailService.java`**: 실제 이메일을 생성하고 발송하는 로직을 담당합니다.
- **`service/ReservationEventConsumer.java`**: 수신한 이벤트를 바탕으로 비즈니스 로직을 수행하고 `MailService`를 호출합니다.

---

## 📥 API 문서 (Event-Driven)

본 서비스는 전통적인 REST API 대신 Kafka 이벤트를 통해 외부 시스템과 통신합니다.

### Kafka Consumer

- **Topic**: `reservation-events` (또는 설정된 다른 토픽)
- **Group ID**: `notification-group`

#### 수신 이벤트: `ReservationEventDto`

서비스가 수신하는 이벤트 메시지의 형식입니다.

**요청 예시 (JSON):**
```json
{
  "reservationId": 101,
  "email": "customer@example.com",
  "concertName": "Awesome Live Concert",
  "concertDate": "2025-12-25T20:00:00",
  "seatNumber": "A12",
  "eventType": "RESERVATION_CONFIRMED",
  "timestamp": "2025-08-01T10:00:00"
}
```

- `eventType` 종류:
  - `RESERVATION_CONFIRMED`: 예약 확정
  - `RESERVATION_CANCELED`: 예약 취소
  - ... (기타 이벤트 타입)

### Actuator API (모니터링)

Spring Boot Actuator를 통해 서비스 상태를 확인할 수 있습니다.

- **Health Check**: `GET /actuator/health`
- **Metrics**: `GET /actuator/metrics`
- **Info**: `GET /actuator/info`

---

## 🍃 환경 변수 설정

프로덕션 환경(`prod` 프로파일)에서 실행 시 아래의 환경 변수가 필요합니다.

| 변수명 | 설명 | 예시 |
| --- | --- | --- |
| `KAFKA_BROKER` | Kafka 브로커 주소 | `kafka-broker1:9092,kafka-broker2:9092` |
| `MAIL_HOST` | SMTP 서버 호스트 | `smtp.example.com` |
| `MAIL_USERNAME` | SMTP 서버 사용자명 | `admin@example.com` |
| `MAIL_PASSWORD` | SMTP 서버 비밀번호 | `your_password` |

**참고**: 이메일 관련 설정은 Spring Cloud Config 서버를 통해 `notification-service-mail.yml` 파일에 정의되어야 합니다.

---

## 🚀 시작하기

### 1. 사전 준비

- Java 17 설치
- Gradle 설치
- Docker (Kafka, Zookeeper, Eureka, Config Server 실행용)

### 2. 외부 서비스 실행

본 서비스를 실행하기 전에 아래의 인프라 서비스들이 실행 중이어야 합니다.

- **Spring Cloud Config Server**: `http://localhost:8888`
- **Spring Cloud Eureka Server**: `http://localhost:8761/eureka`
- **Apache Kafka**: `localhost:9092`

### 3. 프로젝트 빌드 및 실행

```bash
# 1. 프로젝트 클론
git clone https://your-repository-url/notification-service.git
cd notification-service

# 2. Gradle을 사용하여 프로젝트 빌드
./gradlew build

# 3. Spring Boot 애플리케이션 실행
java -jar build/libs/notification-service-0.0.1-SNAPSHOT.jar
```

---

## 📜 라이선스

이 프로젝트는 개인 프로젝트 입니다.
