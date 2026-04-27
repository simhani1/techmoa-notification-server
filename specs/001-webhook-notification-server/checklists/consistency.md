# Spec-Plan 정합성 Checklist: TechMoa Webhook Notification Server

**Purpose**: spec과 기존 plan 산출물 간 요구사항 정합성, 명확성, 추적 가능성을 점검한다. 이 체크리스트는 plan을 재생성하기 위한 것이 아니라, 필요한 경우 기존 plan에 최소 diff만 반영하기 위한 요구사항 품질 점검이다.
**Created**: 2026-04-28
**Feature**: [spec.md](../spec.md), [plan.md](../plan.md)

**Note**: 이 체크리스트는 `/speckit.checklist` 명령으로 생성되었으며, 구현 동작이 아니라 요구사항 문서의 품질과 문서 간 정합성을 검증한다.

## 요구사항 완전성

- [X] CHK001 `OutboxPayload` 입력 필드가 spec, data-model, contract에서 동일한 필수 필드 집합으로 정의되어 있는가? [Completeness, Spec §FR-002, Plan §Technical Context, Data Model §OutboxPayload, Contract §notification-event]
- [X] CHK002 실패 처리 대상의 필수 보존 정보가 spec, data-model, failed-notification contract에서 빠짐없이 일치하는가? [Completeness, Spec §FR-009/FR-010, Data Model §FailedNotification/FailureCause, Contract §failed-notification]
- [X] CHK003 운영 지표 요구사항의 카운터 항목이 spec과 data-model의 `OperationalMetric`에 동일하게 반영되어 있는가? [Completeness, Spec §FR-015/SC-008, Data Model §OperationalMetric]
- [X] CHK004 `.env` 및 `.env.example` 요구사항이 plan, quickstart, 실제 환경 변수 목록에서 모두 추적 가능한가? [Completeness, Plan §Technical Context, Quickstart §Environment, `.env.example`]
- [X] CHK005 실패 원인 분석에 필요한 원본 이벤트 위치 요구사항이 spec, data-model, failed-notification contract에서 누락 없이 표현되어 있는가? [Completeness, Spec §FR-010/FR-016, Data Model §ConsumedEventMetadata/FailureCause, Contract §failed-notification]

## 요구사항 명확성

- [X] CHK006 `pubDate`의 단위가 spec, data-model, notification-event contract에서 같은 의미로 명확히 정의되어 있는가? [Clarity, Spec §Assumptions, Data Model §OutboxPayload, Contract §notification-event]
- [X] CHK007 `deliveryKey` 생성 기준이 중복 추적 요구사항을 구현자가 해석할 수 있을 만큼 명확한가? [Clarity, Spec §FR-014/NFR-006, Data Model §ConsumedEventMetadata]
- [X] CHK008 `webhookUrlHash`가 원본 webhook URL을 대신하는 로그/메트릭 식별자로 쓰인다는 요구가 명확한가? [Clarity, Spec §FR-010/FR-016, Data Model §ConsumedEventMetadata/OperationalMetric]
- [X] CHK009 “같은 처리 흐름에서 실패 기록”이라는 요구가 동기/비동기 허용 범위와 유실 방지 기대를 함께 명확히 설명하는가? [Clarity, Spec §Clarifications/FR-008, Data Model §FailedNotification]
- [X] CHK010 “정확히 HTTP 200 OK만 성공”이라는 정책이 spec, research, plan에서 같은 강도로 표현되어 있는가? [Clarity, Spec §Clarifications/FR-005/FR-006, Plan §Constraints, Research §Webhook HTTP Semantics]

## 요구사항 일관성

- [X] CHK011 spec의 `OutboxPayload` 용어와 plan의 소스 구조(`OutboxPayloadConsumer`, `OutboxPayload`)가 같은 입력 모델을 가리키는가? [Consistency, Spec §Key Entities, Plan §Project Structure]
- [X] CHK012 spec의 “MVP 단일 인스턴스 기준”과 plan의 “multi-instance duplicate reduction remains architecture consideration” 표현이 서로 충돌하지 않는가? [Consistency, Spec §Clarifications/NFR-005, Plan §Scale/Scope]
- [X] CHK013 실패 기록 기본 저장소가 spec의 “지속 가능한 저장소 또는 큐”와 plan/research의 “Kafka failure topic default” 사이에서 모순 없이 연결되는가? [Consistency, Spec §Assumptions, Plan §Storage, Research §Failure Target]
- [X] CHK014 Discord Webhook payload에 포함할 정보가 spec의 `title`, `link`, `pubDate`, `blogName`과 data-model/contract의 payload 정의 사이에서 일치하는가? [Consistency, Spec §Assumptions, Data Model §DiscordWebhookPayload, Contract §discord-webhook-payload]
- [X] CHK015 로그 필드 요구사항이 spec과 data-model의 민감 정보 처리 방향(`webhookUrlHash`)과 충돌하지 않는가? [Consistency, Spec §FR-016, Data Model §ConsumedEventMetadata/OperationalMetric]

## 수용 기준 품질

- [X] CHK016 각 사용자 시나리오의 Given/When/Then이 현재 `OutboxPayload` 입력 계약을 기준으로 작성되어 있는가? [Acceptance Criteria, Spec §User Scenarios]
- [X] CHK017 HTTP 200, non-200, 네트워크 예외, 타임아웃의 성공/실패 기준이 수용 기준과 기능 요구사항에서 모두 측정 가능하게 표현되어 있는가? [Acceptance Criteria, Spec §Acceptance Scenarios/FR-005/FR-006/FR-007]
- [X] CHK018 실패 처리 대상 보존 요구가 수용 기준과 성공 기준에서 원본 payload 및 실패 원인을 객관적으로 확인 가능하게 정의되어 있는가? [Acceptance Criteria, Spec §US2/SC-005]
- [X] CHK019 운영 지표와 로그 요구사항이 운영자가 확인할 수 있는 항목 단위로 충분히 구체화되어 있는가? [Acceptance Criteria, Spec §US3/FR-015/FR-016/SC-007/SC-008]

## 시나리오 및 예외 범위

- [X] CHK020 payload 필수 필드 누락 또는 잘못된 URL 같은 입력 검증 실패 흐름이 실패 처리/로그 요구사항 안에서 의도적으로 다뤄지는가? [Coverage, Spec §Edge Cases, Data Model §OutboxPayload]
- [X] CHK021 webhook URL이 잘못되었을 때 원본 payload 보존, 실패 원인, 상태 코드 없음 처리 기준이 서로 연결되어 있는가? [Coverage, Spec §Edge Cases/FR-011, Data Model §FailureCause]
- [X] CHK022 느린 webhook 응답에 대한 timeout 요구가 spec, plan, quickstart에서 같은 검증 관점으로 표현되어 있는가? [Coverage, Spec §NFR-002/QT-005/SC-009, Plan §Performance Goals, Quickstart §Manual Verification Flow]
- [X] CHK023 중복 소비 가능성에 대한 추적 요구가 중복 방지 구현 요구로 오해되지 않도록 spec과 plan이 구분하고 있는가? [Coverage, Spec §FR-014/NFR-006, Plan §Scale/Scope]

## 비기능 요구사항

- [X] CHK024 성능 요구사항이 “빠르게” 같은 표현에 머무르지 않고 timeout 기반 분류 기준과 연결되어 있는가? [Non-Functional, Spec §NFR-001/NFR-002/SC-009, Plan §Performance Goals]
- [X] CHK025 재시도 금지 요구가 실패 기록 요구와 충돌하지 않도록 spec, research, plan에서 동일하게 표현되어 있는가? [Non-Functional, Spec §FR-012, Plan §Constraints, Research §Webhook Attempt]
- [X] CHK026 observability 요구가 metrics/logging 책임과 Actuator 추가 계획 사이에서 추적 가능한가? [Non-Functional, Spec §FR-015/FR-016, Plan §Primary Dependencies, Research §Metrics]
- [X] CHK027 `.env`를 optional config import로 읽는 계획이 테스트 재현성과 로컬 실행 요구사항을 함께 만족하도록 문서화되어 있는가? [Non-Functional, Plan §Constraints, Quickstart §Environment]

## 의존성 및 가정

- [X] CHK028 Spring/Kotlin 버전을 Gradle 정의 그대로 사용한다는 사용자 요구가 plan의 기술 컨텍스트와 일치하는가? [Dependency, Plan §Technical Context, `build.gradle.kts`]
- [X] CHK029 Kafka 입력 topic과 failure topic이 `.env.example`, quickstart, plan의 storage 결정 사이에서 같은 이름/역할로 설명되어 있는가? [Dependency, `.env.example`, Quickstart §Environment, Plan §Storage]
- [X] CHK030 Spring Boot Actuator 추가 계획이 운영 지표 요구사항을 충족하기 위한 의존성으로 충분히 설명되어 있는가? [Dependency, Spec §FR-015, Plan §Primary Dependencies, Research §Metrics]
- [X] CHK031 `pubDate` epoch milliseconds 가정이 producer와 다를 경우 수정해야 할 문서 위치가 명확히 드러나는가? [Assumption, Spec §Assumptions, Data Model §OutboxPayload, Contract §notification-event]

## 모호성 및 충돌

- [X] CHK032 “알림 이벤트”와 `OutboxPayload`가 같은 입력을 가리킨다는 용어 관계가 독자가 혼동하지 않을 만큼 명확한가? [Ambiguity, Spec §FR-001/FR-002, Data Model §OutboxPayload]
- [X] CHK033 실패 처리 대상 “이동 수”라는 운영 지표 명칭이 실제 요구인 “기록 및 보존”과 충돌하지 않는가? [Ambiguity, Spec §FR-015, Data Model §OperationalMetric]
- [X] CHK034 raw `webhookUrl`을 실패 payload 원본에는 보존하되 로그/메트릭에는 hash를 쓴다는 보안/운영 기준이 문서 간 충돌 없이 표현되어 있는가? [Conflict, Spec §FR-010/FR-016, Data Model §OutboxPayload/ConsumedEventMetadata]
- [X] CHK035 plan 변경이 필요한 spec 수정이 발생할 경우, 기존 plan을 폐기하지 않고 관련 섹션만 diff로 갱신한다는 운영 원칙이 체크리스트 목적에 반영되어 있는가? [Process Consistency, Checklist Purpose]

## Notes

- 이 체크리스트에서 발견된 spec 변경은 기존 plan 재생성이 아니라 기존 plan의 관련 섹션만 최소 수정하는 방식으로 반영한다.
- 체크 항목은 구현 검증이 아니라 요구사항 문서의 완전성, 명확성, 일관성, 측정 가능성 검증을 목적으로 한다.
