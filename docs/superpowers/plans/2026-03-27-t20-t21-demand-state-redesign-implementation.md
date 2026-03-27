# T20-T21 Demand State Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Align T20/T21 so demand status and appointment status follow the approved redesign: auto-created appointments stay `pending` while demands stay `new`, appointment confirmation drives `measuring_scheduled`, completed appointments drive `measuring_done`, and cancelled confirmed appointments roll demands back to `contacted`.

**Architecture:** Keep two linked state machines. `custom_demands.status` remains the business-facing main workflow, while `measure_appointments.status` remains the measurement sub-workflow. The backend becomes the single source of truth for all cross-entity synchronization, and both frontends only display the resulting state and copy without adding their own transition rules.

**Tech Stack:** Java 17, Spring Boot, MyBatis-Plus, JUnit 5, Mockito, React + Ant Design, WeChat Mini Program TypeScript, Markdown/JSON contracts, Node-based contract validation script.

---

## File Map

### Server

- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java`
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/customdemand/service/CustomDemandService.java`
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/appointment/service/MeasureAppointmentServiceTest.java`
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandServiceAutoAppointmentTest.java`
- Create: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandStatusUpdateSyncTest.java`

### Admin Web

- Modify: `/Users/ivanli/Documents/code/EightMall/admin-web/src/constants/customDemandStatus.ts`
- Modify: `/Users/ivanli/Documents/code/EightMall/admin-web/src/pages/demands/index.tsx`

### Mini Program

- Modify: `/Users/ivanli/Documents/code/EightMall/miniprogram/src/types/demand.ts`
- Modify: `/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/demand-detail/index.ts`
- Modify: `/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/demand-detail/index.js`

### Contracts and Docs

- Modify: `/Users/ivanli/Documents/code/EightMall/docs/contracts/custom-demand-status.contract.json`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/contracts/measure-appointment-status.contract.json`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/requirements-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/checklist-phase2-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/api-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/db-schema-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/development-guardrails-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs`

## Task 1: Create a Clean Execution Workspace

**Files:**
- Create: none
- Modify: none
- Test: none

- [ ] **Step 1: Create a dedicated worktree before touching product code**

Run:

```bash
git worktree add ../EightMall-t20-t21-state-redesign -b codex/t20-t21-state-redesign
```

Expected: a sibling worktree is created and checked out on `codex/t20-t21-state-redesign`.

- [ ] **Step 2: Verify the new worktree starts from the current branch tip**

Run:

```bash
cd ../EightMall-t20-t21-state-redesign
git status --short
git rev-parse --abbrev-ref HEAD
```

Expected:

- `git status --short` prints nothing
- current branch is `codex/t20-t21-state-redesign`

- [ ] **Step 3: Copy the approved spec path into the worker notes**

Use this path as the source document for every task:

```text
/Users/ivanli/Documents/code/EightMall/docs/superpowers/specs/2026-03-27-t20-t21-demand-state-redesign.md
```

- [ ] **Step 4: Commit the empty setup only if the team requires a visible branch checkpoint**

Run only if you want an initial checkpoint:

```bash
git commit --allow-empty -m "chore: start T20 T21 state redesign"
```

Expected: branch now has a visible starting point.

### Task 2: Update Contracts and V2 Documents First

**Files:**
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/contracts/custom-demand-status.contract.json`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/contracts/measure-appointment-status.contract.json`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/requirements-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/checklist-phase2-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/api-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/db-schema-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/docs/development-guardrails-commercial-v2.md`
- Modify: `/Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs`
- Test: `node /Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs`

- [ ] **Step 1: Extend the contract validator so the old T21 semantics fail fast**

Add a measure-appointment contract assertion to `/Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs`:

```js
function parseMeasureAutoCreationDemandStatus(relativePath) {
  const content = JSON.parse(readFile(relativePath));
  return content.autoCreation?.sideEffect?.demandStatus ?? null;
}

function parseMeasureSyncRule(relativePath, key) {
  const content = JSON.parse(readFile(relativePath));
  return content.syncRules?.[key] ?? null;
}

// inside main()
assertExactMatch(
  "预约自动创建后的需求状态",
  parseMeasureAutoCreationDemandStatus("docs/contracts/measure-appointment-status.contract.json"),
  "new",
);
assertExactMatch(
  "预约确认后的需求状态",
  parseMeasureSyncRule("docs/contracts/measure-appointment-status.contract.json", "confirmedToDemandStatus"),
  "measuring_scheduled",
);
assertExactMatch(
  "预约取消回退后的需求状态",
  parseMeasureSyncRule("docs/contracts/measure-appointment-status.contract.json", "confirmedCancelledFallback"),
  "contacted",
);
```

- [ ] **Step 2: Run the validator to confirm the current contract still reflects the old behavior**

Run:

```bash
node /Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs
```

Expected: FAIL because `measure-appointment-status.contract.json` still says auto-created appointments push the demand to `measuring_scheduled`.

- [ ] **Step 3: Update the JSON contracts and V2 docs to match the approved redesign**

Apply these concrete changes:

```json
// /docs/contracts/measure-appointment-status.contract.json
{
  "autoCreation": {
    "initialStatus": "pending",
    "sideEffect": {
      "demandStatus": "new"
    }
  },
  "syncRules": {
    "confirmedToDemandStatus": "measuring_scheduled",
    "completedToDemandStatus": "measuring_done",
    "confirmedCancelledFallback": "contacted"
  }
}
```

```markdown
<!-- /docs/requirements-commercial-v2.md -->
- 当用户提交需求单时填写了 `preferredMeasureDate` 和 `measureTimeSlot` 时，系统自动创建一条状态为 `pending` 的量尺预约
- 自动创建预约时，需求单状态保持 `new`
- 商家联系客户后，需求单人工推进到 `contacted`
- 预约从 `pending` 确认到 `confirmed` 时，需求单自动推进到 `measuring_scheduled`
- 已确认预约被取消且没有新的有效预约时，需求单自动回退到 `contacted`
```

```markdown
<!-- /docs/api-commercial-v2.md -->
- `POST /api/app/custom-demands`：若请求体包含 `preferredMeasureDate` 和 `measureTimeSlot`，自动创建 `pending` 预约，但需求单状态保持 `new`
- `PATCH /api/admin/measure-appointments/{id}/status`：当状态更新为 `confirmed` 时，服务端自动把关联需求单推进到 `measuring_scheduled`
- `PATCH /api/admin/custom-demands/{id}/status`：当目标状态为 `measuring_scheduled` 时，服务端必须校验当前预约并自动补齐 `pending -> confirmed`
```

- [ ] **Step 4: Re-run the validator after the docs change**

Run:

```bash
node /Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs
```

Expected: PASS with `Domain contracts are valid.`

- [ ] **Step 5: Commit the documentation and contract baseline**

Run:

```bash
git add \
  docs/contracts/custom-demand-status.contract.json \
  docs/contracts/measure-appointment-status.contract.json \
  docs/requirements-commercial-v2.md \
  docs/checklist-phase2-commercial-v2.md \
  docs/api-commercial-v2.md \
  docs/db-schema-commercial-v2.md \
  docs/development-guardrails-commercial-v2.md \
  scripts/validate-domain-contracts.mjs
git commit -m "docs: align T20 T21 demand and appointment state contracts"
```

### Task 3: Make Appointment Status the Source of Demand Scheduling Sync

**Files:**
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java`
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/appointment/service/MeasureAppointmentServiceTest.java`
- Test: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/appointment/service/MeasureAppointmentServiceTest.java`

- [ ] **Step 1: Add regression tests for the three broken transitions**

Append these tests to `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/appointment/service/MeasureAppointmentServiceTest.java`:

```java
@Test
void createForAdminShouldKeepDemandContactedWhenCreatingPendingAppointment() {
    MeasureAppointmentCreateRequest request = buildCreateRequest();
    CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
    when(customDemandMapper.selectById(100L)).thenReturn(demand);
    when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
    when(measureAppointmentMapper.insert(any(MeasureAppointmentEntity.class))).thenAnswer(invocation -> {
        MeasureAppointmentEntity entity = invocation.getArgument(0);
        entity.setId(300L);
        return 1;
    });

    measureAppointmentService.createForAdmin(request);

    verify(customDemandMapper, never()).updateById(any(CustomDemandEntity.class));
}

@Test
void updateStatusShouldAdvanceDemandToMeasuringScheduledOnConfirm() {
    MeasureAppointmentEntity appointment = buildAppointment(10L, 100L, 200L, MeasureAppointmentStatus.PENDING);
    CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.CONTACTED);
    when(measureAppointmentMapper.selectById(10L)).thenReturn(appointment);
    when(customDemandMapper.selectById(100L)).thenReturn(demand);

    MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
    request.setStatus(MeasureAppointmentStatus.CONFIRMED);

    measureAppointmentService.updateStatus(10L, request);

    verify(customDemandMapper).updateById(argThat(updated ->
        CustomDemandStatus.MEASURING_SCHEDULED.equals(updated.getStatus())));
}

@Test
void updateStatusShouldFallbackDemandToContactedWhenConfirmedAppointmentCancelled() {
    MeasureAppointmentEntity appointment = buildAppointment(10L, 100L, 200L, MeasureAppointmentStatus.CONFIRMED);
    CustomDemandEntity demand = buildDemand(100L, 200L, CustomDemandStatus.MEASURING_SCHEDULED);
    when(measureAppointmentMapper.selectById(10L)).thenReturn(appointment);
    when(customDemandMapper.selectById(100L)).thenReturn(demand);
    when(measureAppointmentMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

    MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
    request.setStatus(MeasureAppointmentStatus.CANCELLED);
    request.setMerchantRemark("客户要求改期，先取消原预约");

    measureAppointmentService.updateStatus(10L, request);

    verify(customDemandMapper).updateById(argThat(updated ->
        CustomDemandStatus.CONTACTED.equals(updated.getStatus())));
}
```

- [ ] **Step 2: Run the appointment service tests and confirm the new assertions fail**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/server
mvn test -Dtest=MeasureAppointmentServiceTest
```

Expected: FAIL because the current implementation still advances demands during appointment creation and only syncs demand status on `completed`.

- [ ] **Step 3: Implement the backend sync rules in `MeasureAppointmentService`**

Replace the create-time sync and add explicit confirm/cancel sync helpers in `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java`:

```java
private MeasureAppointmentResponse createInternal(
        MeasureAppointmentCreateRequest request,
        CustomDemandEntity demand,
        Long userId
) {
    LocalDateTime now = LocalDateTime.now();
    validateCreateRequest(request);
    validateDemandBeforeAppointmentCreate(demand);

    MeasureAppointmentEntity entity = new MeasureAppointmentEntity();
    entity.setDemandId(request.getDemandId());
    entity.setUserId(userId);
    entity.setStatus(MeasureAppointmentStatus.PENDING);
    entity.setContactName(request.getContactName());
    entity.setContactPhone(request.getContactPhone());
    entity.setProvince(request.getProvince());
    entity.setCity(request.getCity());
    entity.setDistrict(request.getDistrict());
    entity.setCommunityName(request.getCommunityName());
    entity.setDetailAddress(request.getDetailAddress());
    entity.setScheduledDate(request.getScheduledDate());
    entity.setTimeSlot(request.getTimeSlot());
    entity.setCustomerRemark(request.getCustomerRemark());
    entity.setCreatedAt(now);
    entity.setUpdatedAt(now);

    insertAppointmentWithRetry(entity, now);

    log.info("measure appointment created, userId={}, appointmentId={}, appointmentNo={}",
            userId, entity.getId(), entity.getAppointmentNo());
    return toResponse(entity);
}

@Transactional
public MeasureAppointmentResponse updateStatus(Long id, MeasureAppointmentStatusUpdateRequest request) {
    MeasureAppointmentEntity entity = getExistingAppointment(id);
    String previousStatus = entity.getStatus();
    LocalDateTime now = LocalDateTime.now();
    // existing validation and field updates stay here
    measureAppointmentMapper.updateById(entity);
    syncDemandStatusOnStatusChange(previousStatus, entity, now);
    return toResponse(entity);
}

private void syncDemandStatusOnStatusChange(String previousStatus, MeasureAppointmentEntity entity, LocalDateTime now) {
    if (MeasureAppointmentStatus.CONFIRMED.equals(entity.getStatus())) {
        syncDemandStatus(entity.getDemandId(), CustomDemandStatus.MEASURING_SCHEDULED, now);
        return;
    }
    if (MeasureAppointmentStatus.COMPLETED.equals(entity.getStatus())) {
        syncDemandStatus(entity.getDemandId(), CustomDemandStatus.MEASURING_DONE, now);
        return;
    }
    if (MeasureAppointmentStatus.CANCELLED.equals(entity.getStatus())
            && MeasureAppointmentStatus.CONFIRMED.equals(previousStatus)
            && findCurrentAppointmentByDemandId(entity.getDemandId()) == null) {
        syncDemandStatus(entity.getDemandId(), CustomDemandStatus.CONTACTED, now);
    }
}

private void syncDemandStatus(Long demandId, String targetStatus, LocalDateTime now) {
    CustomDemandEntity demand = getExistingDemand(demandId);
    demand.setStatus(targetStatus);
    demand.setUpdatedAt(now);
    customDemandMapper.updateById(demand);
}
```

- [ ] **Step 4: Re-run the backend tests until they pass**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/server
mvn test -Dtest=MeasureAppointmentServiceTest
```

Expected: PASS.

- [ ] **Step 5: Commit the appointment synchronization change**

Run:

```bash
git add \
  server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java \
  server/src/test/java/com/eightmall/modules/appointment/service/MeasureAppointmentServiceTest.java
git commit -m "fix: sync demand status from appointment transitions"
```

### Task 4: Make Demand Status Updates Appointment-Aware

**Files:**
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/customdemand/service/CustomDemandService.java`
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java`
- Modify: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandServiceAutoAppointmentTest.java`
- Create: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandStatusUpdateSyncTest.java`
- Test: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandServiceAutoAppointmentTest.java`
- Test: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandStatusUpdateSyncTest.java`

- [ ] **Step 1: Fix the stale auto-appointment regression test to assert demand stays `new`**

Update `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandServiceAutoAppointmentTest.java`:

```java
@Test
void createShouldAutoCreatePendingAppointmentWithoutAdvancingDemandStatus() {
    CustomDemandCreateRequest request = buildCreateRequestWithMeasureInfo();
    Long userId = 100L;

    when(customDemandMapper.insert(any(CustomDemandEntity.class))).thenAnswer(invocation -> {
        CustomDemandEntity entity = invocation.getArgument(0);
        entity.setId(1L);
        return 1;
    });

    MeasureAppointmentEntity appointment = new MeasureAppointmentEntity();
    appointment.setId(10L);
    appointment.setAppointmentNo("APP202604030001");
    appointment.setStatus(MeasureAppointmentStatus.PENDING);
    when(measureAppointmentService.createAutoAppointment(
            eq(1L), eq(userId), any(), any(), any(), any(), any(), any(), any(), any(), any()
    )).thenReturn(appointment);

    CustomDemandResponse response = customDemandService.create(userId, request);

    assertEquals(CustomDemandStatus.NEW, response.getStatus());
    verify(customDemandMapper, never()).updateById(any(CustomDemandEntity.class));
}
```

- [ ] **Step 2: Add failing tests for demand-page scheduling behavior**

Create `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandStatusUpdateSyncTest.java`:

```java
@ExtendWith(MockitoExtension.class)
class CustomDemandStatusUpdateSyncTest {

    @Mock private CustomDemandMapper customDemandMapper;
    @Mock private CustomDemandFileMapper customDemandFileMapper;
    @Mock private ProductMapper productMapper;
    @Mock private MeasureAppointmentService measureAppointmentService;

    @InjectMocks
    private CustomDemandService customDemandService;

    @Test
    void updateStatusShouldConfirmPendingAppointmentWhenSchedulingDemand() {
        Long demandId = 100L;
        CustomDemandEntity demand = buildDemand(demandId, 200L, CustomDemandStatus.CONTACTED);
        when(customDemandMapper.selectById(demandId)).thenReturn(demand, buildDemand(demandId, 200L, CustomDemandStatus.MEASURING_SCHEDULED));

        CustomDemandStatusUpdateRequest request = new CustomDemandStatusUpdateRequest();
        request.setStatus(CustomDemandStatus.MEASURING_SCHEDULED);

        customDemandService.updateStatus(demandId, request);

        verify(measureAppointmentService).ensureConfirmedForDemandScheduling(demandId);
    }

    @Test
    void updateStatusShouldRejectSchedulingWithoutConfirmableAppointment() {
        Long demandId = 100L;
        CustomDemandEntity demand = buildDemand(demandId, 200L, CustomDemandStatus.CONTACTED);
        when(customDemandMapper.selectById(demandId)).thenReturn(demand);
        doThrow(new BusinessException(ApiCode.BAD_REQUEST, "请先创建并确认预约"))
                .when(measureAppointmentService).ensureConfirmedForDemandScheduling(demandId);

        CustomDemandStatusUpdateRequest request = new CustomDemandStatusUpdateRequest();
        request.setStatus(CustomDemandStatus.MEASURING_SCHEDULED);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customDemandService.updateStatus(demandId, request)
        );

        assertEquals(ApiCode.BAD_REQUEST, exception.getCode());
    }
}
```

- [ ] **Step 3: Run the targeted demand tests and confirm the new demand-sync tests fail**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/server
mvn test -Dtest=CustomDemandServiceAutoAppointmentTest,CustomDemandStatusUpdateSyncTest
```

Expected: FAIL because `CustomDemandService.updateStatus()` currently does not coordinate with appointments at all.

- [ ] **Step 4: Implement the demand-page bridge to appointment confirmation**

Add an appointment helper in `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java` and call it from `/Users/ivanli/Documents/code/EightMall/server/src/main/java/com/eightmall/modules/customdemand/service/CustomDemandService.java`:

```java
@Transactional
public void ensureConfirmedForDemandScheduling(Long demandId) {
    MeasureAppointmentEntity current = findCurrentAppointmentByDemandId(demandId);
    if (current == null) {
        throw new BusinessException(ApiCode.BAD_REQUEST, "请先创建并确认预约");
    }
    if (MeasureAppointmentStatus.CONFIRMED.equals(current.getStatus())) {
        return;
    }
    if (!MeasureAppointmentStatus.PENDING.equals(current.getStatus())) {
        throw new BusinessException(ApiCode.BAD_REQUEST, "当前预约状态不允许安排量尺");
    }

    MeasureAppointmentStatusUpdateRequest request = new MeasureAppointmentStatusUpdateRequest();
    request.setStatus(MeasureAppointmentStatus.CONFIRMED);
    updateStatus(current.getId(), request);
}
```

```java
@Transactional
public CustomDemandResponse updateStatus(Long demandId, CustomDemandStatusUpdateRequest request) {
    CustomDemandEntity entity = getExistingDemand(demandId);
    String targetStatus = request.getStatus();

    if (CustomDemandStatus.MEASURING_SCHEDULED.equals(targetStatus)) {
        measureAppointmentService.ensureConfirmedForDemandScheduling(demandId);
        entity = getExistingDemand(demandId);
        if (request.getRemark() != null && !request.getRemark().isBlank()) {
            entity.setLatestFollowRecord(request.getRemark());
            entity.setUpdatedAt(LocalDateTime.now());
            customDemandMapper.updateById(entity);
        }
        return toResponse(entity, true);
    }

    if (CustomDemandStatus.MEASURING_DONE.equals(targetStatus)) {
        MeasureAppointmentEntity currentAppointment = measureAppointmentService.findCurrentAppointmentByDemandId(demandId);
        if (currentAppointment == null || !MeasureAppointmentStatus.COMPLETED.equals(currentAppointment.getStatus())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "请先完成量尺预约，再更新需求单为量尺完成");
        }
    }

    // keep the existing normal transition logic for other statuses
}
```

- [ ] **Step 5: Re-run the demand tests and commit the demand-side sync**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/server
mvn test -Dtest=CustomDemandServiceAutoAppointmentTest,CustomDemandStatusUpdateSyncTest
```

Expected: PASS.

Then commit:

```bash
git add \
  server/src/main/java/com/eightmall/modules/customdemand/service/CustomDemandService.java \
  server/src/main/java/com/eightmall/modules/appointment/service/MeasureAppointmentService.java \
  server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandServiceAutoAppointmentTest.java \
  server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandStatusUpdateSyncTest.java
git commit -m "fix: couple demand scheduling actions to appointment state"
```

### Task 5: Align Admin and Mini Program Copy With the New Semantics

**Files:**
- Modify: `/Users/ivanli/Documents/code/EightMall/admin-web/src/constants/customDemandStatus.ts`
- Modify: `/Users/ivanli/Documents/code/EightMall/admin-web/src/pages/demands/index.tsx`
- Modify: `/Users/ivanli/Documents/code/EightMall/miniprogram/src/types/demand.ts`
- Modify: `/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/demand-detail/index.ts`
- Modify: `/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/demand-detail/index.js`
- Test: `npm run build` in `/Users/ivanli/Documents/code/EightMall/admin-web`
- Test: `npm run typecheck` in `/Users/ivanli/Documents/code/EightMall/miniprogram`
- Test: `npm run build` in `/Users/ivanli/Documents/code/EightMall/miniprogram`

- [ ] **Step 1: Change the demand-status labels to match the approved wording**

Update `/Users/ivanli/Documents/code/EightMall/admin-web/src/constants/customDemandStatus.ts` and `/Users/ivanli/Documents/code/EightMall/miniprogram/src/types/demand.ts`:

```ts
export const CUSTOM_DEMAND_STATUS_FILTER_OPTIONS = [
  { label: "全部状态", value: "" },
  { label: "待跟进", value: "new" },
  { label: "已联系", value: "contacted" },
  { label: "已安排量尺", value: "measuring_scheduled" },
  { label: "量尺完成", value: "measuring_done" },
  { label: "已报价", value: "quoted" },
  { label: "已转化", value: "converted" },
  { label: "已关闭", value: "closed" },
] as const;

export const DEMAND_STATUS_MAP: Record<CustomDemandStatus, string> = {
  new: "待跟进",
  contacted: "已联系",
  measuring_scheduled: "已安排量尺",
  measuring_done: "量尺完成",
  quoted: "已报价",
  converted: "已转化",
  closed: "已关闭",
};
```

- [ ] **Step 2: Make the admin demand drawer explain the scheduling side effect**

Change the status options in `/Users/ivanli/Documents/code/EightMall/admin-web/src/pages/demands/index.tsx` so the drawer does not imply every status is a free-form manual change:

```tsx
const availableStatusOptions = CUSTOM_DEMAND_STATUS_FILTER_OPTIONS.filter((option) => {
  if (!currentDemand || option.value === "" || option.value === currentDemand.status) {
    return false;
  }
  if (option.value === "measuring_scheduled" && !currentDemand.currentAppointment) {
    return false;
  }
  if (option.value === "measuring_done" && currentDemand.currentAppointment?.status !== "completed") {
    return false;
  }
  return true;
});

<Select
  value={newStatus}
  style={{ width: 160 }}
  placeholder="选择目标状态"
  options={availableStatusOptions}
  onChange={(value) => {
    setNewStatus(value as CustomDemandStatus);
    setClosedReason("");
  }}
/>;

{newStatus === "measuring_scheduled" && (
  <Typography.Text type="secondary">
    确认更新后，系统会自动校验当前预约；若预约仍为“待确认”，将一并确认为“已确认”。
  </Typography.Text>
)}
```

- [ ] **Step 3: Regenerate the mini-program demand detail copy and keep the appointment card as a child view**

The mini-program detail page already uses `DEMAND_STATUS_MAP`, so the only required code-level change is to preserve the two-layer display and ensure the JS build artifact is refreshed:

```ts
// /miniprogram/src/pages/demand-detail/index.ts
const demand = {
  ...demandData,
  statusText: DEMAND_STATUS_MAP[demandData.status] || demandData.status,
};
```

After editing the TypeScript source, update the generated JavaScript file:

```text
/Users/ivanli/Documents/code/EightMall/miniprogram/src/pages/demand-detail/index.js
```

- [ ] **Step 4: Run the frontend verification commands**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/admin-web
npm run build
```

Expected: PASS.

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/miniprogram
npm run typecheck
npm run build
```

Expected: both commands PASS.

- [ ] **Step 5: Commit the frontend alignment**

Run:

```bash
git add \
  admin-web/src/constants/customDemandStatus.ts \
  admin-web/src/pages/demands/index.tsx \
  miniprogram/src/types/demand.ts \
  miniprogram/src/pages/demand-detail/index.ts \
  miniprogram/src/pages/demand-detail/index.js
git commit -m "fix: align demand progress copy with appointment workflow"
```

### Task 6: Run the Integrated Regression Pack

**Files:**
- Modify: none
- Test: `/Users/ivanli/Documents/code/EightMall/scripts/validate-domain-contracts.mjs`
- Test: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/appointment/service/MeasureAppointmentServiceTest.java`
- Test: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandServiceAutoAppointmentTest.java`
- Test: `/Users/ivanli/Documents/code/EightMall/server/src/test/java/com/eightmall/modules/customdemand/service/CustomDemandStatusUpdateSyncTest.java`

- [ ] **Step 1: Run contract validation**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall
node scripts/validate-domain-contracts.mjs
```

Expected: PASS with `Domain contracts are valid.`

- [ ] **Step 2: Run the backend regression subset**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/server
mvn test -Dtest=CustomDemandStatusContractTest,MeasureAppointmentServiceTest,CustomDemandServiceAutoAppointmentTest,CustomDemandStatusUpdateSyncTest
```

Expected: PASS.

- [ ] **Step 3: Re-run the two frontend build checks if any file changed after review**

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/admin-web
npm run build
```

Run:

```bash
cd /Users/ivanli/Documents/code/EightMall/miniprogram
npm run typecheck
npm run build
```

Expected: PASS.

- [ ] **Step 4: Perform the manual smoke checklist**

Check these exact flows in a local environment:

```text
1. 提交需求并填写上门日期/时间 -> 需求单状态显示“待跟进”，预约状态显示“待确认”
2. 后台把需求单改成“已联系” -> 预约仍保持“待确认”
3. 后台在预约页确认预约 -> 需求单自动显示“已安排量尺”
4. 后台在需求单页直接点“已安排量尺” -> 系统自动补齐预约为“已确认”
5. 后台取消已确认预约且无新有效预约 -> 需求单自动回退到“已联系”
6. 后台完成量尺 -> 需求单自动进入“量尺完成”
```

- [ ] **Step 5: Commit only if the manual smoke uncovered a last-mile fix**

If no code changes were needed, do not create an extra commit. If a small fix was required, use:

```bash
git add <exact files>
git commit -m "fix: polish T20 T21 state redesign regression"
```

## Self-Review

- Spec coverage:
  - Auto-create pending appointment while keeping demand `new`: covered in Task 2 and Task 4.
  - `pending -> confirmed` drives `measuring_scheduled`: covered in Task 3.
  - Demand-page “已安排量尺” remains usable without drifting state: covered in Task 4 and Task 5.
  - Cancelled confirmed appointment falls back to `contacted`: covered in Task 3 and Task 6.
  - Mini-program wording changes from `量尺安排中` to `已安排量尺`: covered in Task 5.
  - T22-T27 safety via docs/contracts: covered in Task 2.
- Placeholder scan:
  - No `TODO` or `TBD` placeholders remain.
  - Every test command and file path is explicit.
- Type consistency:
  - `CustomDemandStatus.MEASURING_SCHEDULED`, `MeasureAppointmentStatus.CONFIRMED`, and `ensureConfirmedForDemandScheduling(Long demandId)` are used consistently across backend tasks.
