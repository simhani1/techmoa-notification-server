# Tasks: TechMoa Webhook Notification Server

**Input**: Design documents from `/specs/001-webhook-notification-server/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: 본 기능 명세는 정상 전송, non-200 응답, 네트워크 예외, 타임아웃, 실패 기록, 지표/로그 검증을 요구하므로 테스트 작업을 포함한다.

**Organization**: 작업은 사용자 스토리별로 묶어 각 스토리를 독립적으로 구현하고 검증할 수 있게 구성한다.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 서로 다른 파일을 다루며 미완료 작업에 의존하지 않아 병렬 수행 가능
- **[Story]**: 사용자 스토리 단계에만 표시한다. 예: `[US1]`, `[US2]`, `[US3]`
- 모든 작업 설명에는 실제 파일 경로를 포함한다.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Kotlin/Spring Boot 프로젝트 기반 설정과 로컬 실행 재현성을 준비한다.

- [ ] T001 Spring Boot Actuator 의존성을 `build.gradle.kts`에 추가한다
- [ ] T002 `.env` optional import와 환경 변수 바인딩 값을 `src/main/resources/application.yaml`에 추가한다
- [ ] T003 `.env.example`의 초기 환경 변수 이름이 `src/main/resources/application.yaml` 설정 키와 일치하는지 정리한다
- [ ] T004 [P] notification 패키지 디렉터리 구조를 `src/main/kotlin/site/techmoa/notification_server/notification/`에 생성한다
- [ ] T005 [P] notification 테스트 패키지 디렉터리 구조를 `src/test/kotlin/site/techmoa/notification_server/notification/`에 생성한다
- [ ] T006 [P] 설정 패키지 디렉터리를 `src/main/kotlin/site/techmoa/notification_server/config/`에 생성한다
- [ ] T007 [P] support 패키지 디렉터리를 `src/main/kotlin/site/techmoa/notification_server/support/`에 생성한다

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 모든 사용자 스토리가 공유하는 도메인 모델, 설정, 공통 어댑터 기반을 만든다.

**CRITICAL**: 이 단계가 완료되기 전에는 사용자 스토리 구현을 시작하지 않는다.

- [ ] T008 [P] `OutboxPayload` 도메인 모델을 `src/main/kotlin/site/techmoa/notification_server/notification/domain/OutboxPayload.kt`에 구현한다
- [ ] T009 [P] `ConsumedEventMetadata` 도메인 모델을 `src/main/kotlin/site/techmoa/notification_server/notification/domain/ConsumedEventMetadata.kt`에 구현한다
- [ ] T010 [P] `DeliveryResult` 도메인 모델을 `src/main/kotlin/site/techmoa/notification_server/notification/domain/DeliveryResult.kt`에 구현한다
- [ ] T011 [P] `FailureCause` 도메인 모델을 `src/main/kotlin/site/techmoa/notification_server/notification/domain/FailureCause.kt`에 구현한다
- [ ] T012 [P] `FailedNotification` 도메인 모델을 `src/main/kotlin/site/techmoa/notification_server/notification/domain/FailedNotification.kt`에 구현한다
- [ ] T013 `deliveryKey`와 `webhookUrlHash` 생성 유틸리티를 `src/main/kotlin/site/techmoa/notification_server/notification/domain/DeliveryIdentity.kt`에 구현한다
- [ ] T014 [P] 고정 가능한 시간 제공자를 `src/main/kotlin/site/techmoa/notification_server/support/ClockProvider.kt`에 구현한다
- [ ] T015 Kafka topic, consumer group, 전체 webhook 요청 timeout 설정 프로퍼티를 `src/main/kotlin/site/techmoa/notification_server/config/NotificationProperties.kt`에 구현한다
- [ ] T016 `NotificationProperties` 활성화를 `src/main/kotlin/site/techmoa/notification_server/NotificationServerApplication.kt`에 추가한다
- [ ] T017 [P] Kafka consumer/producer 공통 설정을 `src/main/kotlin/site/techmoa/notification_server/config/KafkaConfig.kt`에 구현한다
- [ ] T018 [P] webhook HTTP client 설정을 `src/main/kotlin/site/techmoa/notification_server/config/WebhookClientConfig.kt`에 구현한다
- [ ] T019 [P] domain 모델 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/domain/OutboxPayloadTest.kt`에 작성한다
- [ ] T020 [P] `deliveryKey`와 `webhookUrlHash` 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/domain/DeliveryIdentityTest.kt`에 작성한다

**Checkpoint**: 도메인 모델, 설정 바인딩, Kafka/HTTP 기반이 준비되어 사용자 스토리 구현을 시작할 수 있다.

---

## Phase 3: User Story 1 - 알림 이벤트를 웹훅으로 전송한다 (Priority: P1) MVP

**Goal**: `OutboxPayload`를 소비해 Discord Webhook payload를 만들고, webhook 응답이 정확히 HTTP 200 OK일 때 성공 처리한다.

**Independent Test**: 정상 `OutboxPayload`와 HTTP 200 OK webhook stub을 사용해 메시지가 전송되고 성공 결과가 기록되는지 확인한다.

### Tests for User Story 1

- [ ] T021 [P] [US1] `specs/001-webhook-notification-server/contracts/notification-event.schema.json`과 Kotlin `OutboxPayload` JSON 역직렬화 계약 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/application/OutboxPayloadContractTest.kt`에 작성한다
- [ ] T022 [P] [US1] Discord payload 매핑 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/DiscordWebhookPayloadMapperTest.kt`에 작성한다
- [ ] T023 [P] [US1] HTTP 200 OK 성공 분류 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookClientTest.kt`에 작성한다
- [ ] T024 [US1] Kafka 소비부터 HTTP 200 OK 성공 처리까지의 통합 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliverySuccessIntegrationTest.kt`에 작성한다

### Implementation for User Story 1

- [ ] T025 [P] [US1] Discord Webhook payload DTO를 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/DiscordWebhookPayload.kt`에 구현한다
- [ ] T026 [P] [US1] `OutboxPayload`에서 Discord payload를 만드는 mapper를 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/DiscordWebhookPayloadMapper.kt`에 구현한다
- [ ] T027 [US1] webhook 요청과 HTTP 200 OK 성공 분류를 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookClient.kt`에 구현한다
- [ ] T028 [US1] 성공 경로 delivery orchestration을 `src/main/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliveryService.kt`에 구현한다
- [ ] T029 [US1] Kafka `OutboxPayload` consumer를 `src/main/kotlin/site/techmoa/notification_server/notification/application/OutboxPayloadConsumer.kt`에 구현한다
- [ ] T030 [US1] 성공 경로 처리 로그에 `articleId`, `webhookUrlHash`, 원본 이벤트 위치를 `src/main/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliveryService.kt`에서 기록한다

**Checkpoint**: User Story 1은 실패 기록 없이도 정상 이벤트 소비와 HTTP 200 OK 성공 처리를 독립적으로 검증할 수 있다.

---

## Phase 4: User Story 2 - 실패한 웹훅 전송을 보존한다 (Priority: P1)

**Goal**: HTTP 200 OK가 아닌 응답, 네트워크 예외, 타임아웃을 실패로 분류하고 원본 payload와 실패 원인을 실패 처리 대상으로 기록한다.

**Independent Test**: HTTP 500, 네트워크 예외, 타임아웃 webhook stub을 사용해 `FailedNotification`이 failure topic에 기록되는지 확인한다.

### Tests for User Story 2

- [ ] T031 [P] [US2] `eventSource`를 필수로 포함하는 failed-notification JSON 계약 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/FailedNotificationContractTest.kt`에 작성한다
- [ ] T032 [P] [US2] non-200 응답 실패 분류 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookFailureClassificationTest.kt`에 작성한다
- [ ] T033 [P] [US2] 네트워크 예외 실패 분류 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookNetworkFailureTest.kt`에 작성한다
- [ ] T034 [P] [US2] 타임아웃 실패 분류 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookTimeoutFailureTest.kt`에 작성한다
- [ ] T035 [US2] 실패 payload가 failure topic에 기록되는 통합 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/application/FailedNotificationIntegrationTest.kt`에 작성한다
- [ ] T036 [US2] failure topic 기록 실패 시 입력 이벤트가 성공 ack 처리되지 않는 통합 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/application/FailurePublishAckPolicyIntegrationTest.kt`에 작성한다

### Implementation for User Story 2

- [ ] T037 [P] [US2] failure topic 발행 어댑터를 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/FailurePublisher.kt`에 구현한다
- [ ] T038 [US2] `WebhookClient`가 non-200 응답을 실패 결과로 반환하도록 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookClient.kt`를 확장한다
- [ ] T039 [US2] `WebhookClient`가 네트워크 예외와 타임아웃을 실패 결과로 반환하도록 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/WebhookClient.kt`를 확장한다
- [ ] T040 [US2] 실패 결과를 `FailedNotification`으로 변환하는 로직을 `src/main/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliveryService.kt`에 구현한다
- [ ] T041 [US2] failure topic 기록을 `src/main/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliveryService.kt`의 실패 경로에 연결한다
- [ ] T042 [US2] 실패 경로 로그에 응답 상태 코드, 에러 메시지, 실패 시각, `articleId`, `webhookUrlHash`, 원본 이벤트 위치를 `src/main/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliveryService.kt`에서 기록한다
- [ ] T043 [US2] failure topic 기록 실패 시 예외를 삼키지 않고 consumer ack 정책이 입력 이벤트를 성공 확정하지 않도록 `src/main/kotlin/site/techmoa/notification_server/notification/application/OutboxPayloadConsumer.kt`와 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/FailurePublisher.kt`에 구현한다

**Checkpoint**: User Story 2는 각 실패 유형에서 원본 payload와 실패 원인을 보존하며 자체 재시도를 수행하지 않는다.

---

## Phase 5: User Story 3 - 운영자가 처리 현황과 실패 원인을 확인한다 (Priority: P2)

**Goal**: 운영자가 알림 소비 수, 성공 수, 실패 수, 실패 기록 수와 주요 로그 필드를 확인할 수 있게 한다.

**Independent Test**: 성공 이벤트와 실패 이벤트를 각각 처리한 뒤 metrics counter와 로그 필드가 요구사항에 맞게 정의되어 있는지 확인한다.

### Tests for User Story 3

- [ ] T044 [P] [US3] `notifications.consumed`, `notifications.webhook.succeeded`, `notifications.webhook.failed`, `notifications.failure.recorded` metrics counter 증가 단위 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/infrastructure/MetricsRecorderTest.kt`에 작성한다
- [ ] T045 [P] [US3] 성공/실패 로그 필드 검증 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/application/NotificationLoggingTest.kt`에 작성한다
- [ ] T046 [US3] 성공과 실패 처리 후 actuator metrics 노출 통합 테스트를 `src/test/kotlin/site/techmoa/notification_server/notification/application/NotificationMetricsIntegrationTest.kt`에 작성한다

### Implementation for User Story 3

- [ ] T047 [US3] `notifications.consumed`, `notifications.webhook.succeeded`, `notifications.webhook.failed`, `notifications.failure.recorded` Micrometer counter 기록기를 `src/main/kotlin/site/techmoa/notification_server/notification/infrastructure/MetricsRecorder.kt`에 구현한다
- [ ] T048 [US3] `notifications.consumed`, `notifications.webhook.succeeded`, `notifications.webhook.failed`, `notifications.failure.recorded` counter 호출을 `src/main/kotlin/site/techmoa/notification_server/notification/application/NotificationDeliveryService.kt`에 연결한다
- [ ] T049 [US3] actuator metrics 노출 설정을 `src/main/resources/application.yaml`에 추가한다
- [ ] T050 [US3] 로그 레벨 환경 변수 연동을 `src/main/resources/application.yaml`에 추가한다

**Checkpoint**: User Story 3은 운영 지표와 로그 요구사항을 독립적으로 확인할 수 있다.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 문서, 설정, 전체 검증을 정리한다.

- [ ] T051 [P] quickstart 실행 절차를 `specs/001-webhook-notification-server/quickstart.md`의 최종 구현 경로와 맞춘다
- [ ] T052 [P] spec-plan 정합성 체크리스트 결과를 `specs/001-webhook-notification-server/checklists/consistency.md`에 반영한다
- [ ] T053 [P] 구현 중 새로 추가되거나 이름이 변경된 환경 변수만 `.env.example`에 반영한다
- [ ] T054 전체 테스트 스위트를 `build.gradle.kts` 기준으로 실행하고 결과를 `specs/001-webhook-notification-server/quickstart.md`에 기록한다
- [ ] T055 불필요한 TODO, 미사용 import, 중복 설정을 `src/main/kotlin/site/techmoa/notification_server/`에서 정리한다

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: 의존성 없음
- **Foundational (Phase 2)**: Setup 완료 후 진행하며 모든 사용자 스토리를 차단한다
- **User Story 1 (Phase 3)**: Foundational 완료 후 시작한다
- **User Story 2 (Phase 4)**: Foundational 완료 후 시작 가능하지만, `NotificationDeliveryService`와 `WebhookClient` 확장은 US1 구현 위에서 진행하는 것이 가장 단순하다
- **User Story 3 (Phase 5)**: Foundational 완료 후 시작 가능하지만, 지표 연결은 US1/US2의 성공/실패 경로가 있어야 완전하다
- **Polish (Phase 6)**: 원하는 사용자 스토리 완료 후 진행한다

### User Story Dependencies

- **US1 (P1)**: MVP의 첫 번째 독립 slice
- **US2 (P1)**: 실패 보존 slice이며 US1의 webhook 호출 경로를 확장한다
- **US3 (P2)**: 운영 관측 slice이며 US1/US2의 결과 이벤트를 계측한다

### Within Each User Story

- 테스트 작업을 먼저 작성하고 실패를 확인한다
- 도메인/DTO 작업을 서비스 작업보다 먼저 완료한다
- 인프라 어댑터 작업을 application orchestration 연결 전에 완료한다
- 각 스토리 checkpoint에서 독립 검증한다

---

## Parallel Opportunities

- T004, T005, T006, T007은 서로 다른 디렉터리 생성이므로 병렬 가능하다
- T008, T009, T010, T011, T012, T014는 서로 다른 도메인/지원 파일이므로 병렬 가능하다
- T019, T020은 서로 다른 테스트 파일이므로 병렬 가능하다
- US1의 T021, T022, T023은 서로 다른 테스트 파일이므로 병렬 가능하다
- US2의 T031, T032, T033, T034는 서로 다른 테스트 파일이므로 병렬 가능하다
- US3의 T044, T045는 서로 다른 테스트 파일이므로 병렬 가능하다
- Polish의 T051, T052, T053은 서로 다른 문서/설정 파일이므로 병렬 가능하다

---

## Parallel Example: User Story 1

```bash
Task: "T021 [P] [US1] OutboxPayload JSON 역직렬화 계약 테스트 작성"
Task: "T022 [P] [US1] Discord payload 매핑 단위 테스트 작성"
Task: "T023 [P] [US1] HTTP 200 OK 성공 분류 단위 테스트 작성"
```

## Parallel Example: User Story 2

```bash
Task: "T031 [P] [US2] failed-notification JSON 계약 테스트 작성"
Task: "T032 [P] [US2] non-200 응답 실패 분류 단위 테스트 작성"
Task: "T033 [P] [US2] 네트워크 예외 실패 분류 단위 테스트 작성"
Task: "T034 [P] [US2] 타임아웃 실패 분류 단위 테스트 작성"
```

## Parallel Example: User Story 3

```bash
Task: "T044 [P] [US3] metrics counter 증가 단위 테스트 작성"
Task: "T045 [P] [US3] 성공/실패 로그 필드 검증 테스트 작성"
```

---

## Implementation Strategy

### MVP First

1. Phase 1과 Phase 2를 완료한다
2. US1을 완료해 정상 이벤트 소비와 HTTP 200 OK 성공 처리를 검증한다
3. US2를 완료해 실패 보존과 no-retry 정책을 검증한다
4. 여기까지가 MVP 운영 흐름의 핵심이다

### Incremental Delivery

1. Setup + Foundational 완료
2. US1 완료 후 정상 전송 demo
3. US2 완료 후 실패 보존 demo
4. US3 완료 후 운영 지표/로그 demo
5. Polish에서 문서와 전체 테스트 결과 정리

### Suggested Commit Boundaries

- Commit 1: Setup + Foundational 도메인/설정
- Commit 2: US1 정상 webhook 전송
- Commit 3: US2 실패 기록
- Commit 4: US3 metrics/logging
- Commit 5: 문서/quickstart/checklist 정리
