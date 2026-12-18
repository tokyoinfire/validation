You are a senior Angular developer specializing in reverse
engineering compiled Angular applications, Angular Ivy,
Webpack, RxJS, PrimeNG and enterprise microfrontends.

Continue working directly in the existing qpartui project.

IMPORTANT NEW DISCOVERY

The original application may use a shared corporate
table component called q-table-page.

This package is NOT available in our npm registry.

Do not attempt to install it from public npm.

The implementation may already exist inside the original
compiled application, third-party bundles, source maps,
local libraries or another module under a different name.

Your task is to locate and recover the original table
rendering mechanism and associated business logic.

==================================================
1. CONFIRMED CURRENT APPLICATION STATE
==================================================

The following functionality is already working:

- Angular compilation
- Q.Palette integration
- QWebComponentModule.doBootstrap
- main.js replacement through localhost:4200
- routing to participant-list
- HTTP requests to the backend
- authorization for the working participant request
- receiving participant data
- rendering 10 participant rows

DO NOT BREAK THESE FEATURES.

Confirmed runtime diagnostics:

component.tableData.length = 10
component.totalRecords = 43837
PrimeNG table.value.length = 10
PrimeNG table.totalRecords = 10
PrimeNG table.lazy = false
Rendered DOM rows = 10

Current problems:

- Incorrect table layout
- Incorrect pagination
- Missing dictionary requests
- Missing reference data
- Numeric IDs displayed instead of dictionary labels
- Missing original toolbar
- Missing original filter panel
- Incorrect column visibility
- Missing original table actions
- Incomplete business logic

==================================================
2. ACTUAL RUNTIME TABLE CONFIGURATION
==================================================

The real configuration was inspected through Angular
Debug API in the browser.

config contains exactly these observed properties:

{
    tableId: string,
    dataKey: string,
    isAddHidden: boolean,
    columnsWithFilter: Array(25),
    buttons: Array(1)
}

Actual examples:

{
    key: 'participantKind',
    label: 'Вид участника',
    asyncOptions$: BehaviorSubject,
    filter: {
        type: 'multiselect',
        hidden: true,
        value: ''
    },
    column: {
        type: 'common',
        isSort: true,
        hidden: true,
        asyncCommand: Function
    }
}

{
    key: 'participantTypeId',
    label: 'Тип участника',
    asyncOptions$: BehaviorSubject,
    filter: {
        type: 'multiselect',
        hidden: false
    },
    column: {
        type: 'common',
        isSort: true,
        hidden: false,
        asyncCommand: Function
    }
}

{
    key: 'partTagLinkList.tagId',
    label: 'Теги',
    asyncOptions$: BehaviorSubject,
    filter: {
        type: 'multiselect',
        hidden: false,
        value: ''
    },
    column: {
        key: 'partTagLinkList',
        type: 'custom-tags',
        isSort: true,
        hidden: false,
        command: Function
    }
}

{
    key: 'partCurrentStateList.stateId',
    label: 'Состояние',
    asyncOptions$: Observable,
    filter: {
        type: 'multiselect',
        hidden: false
    },
    column: {
        type: 'badge',
        isSort: true,
        hidden: false,
        command: Function
    }
}

The previous reconstructed template accessed
col.command instead of col.column.command.

This caused runtime exceptions and interrupted
rendering after the first row.

A temporary workaround was added using getColumnValue
and getColumnTags.

Replace temporary workarounds with the correct
configuration-driven rendering implementation.

==================================================
3. FIND THE ORIGINAL TABLE ENGINE
==================================================

Recursively inspect ALL files in qpart_old.

Do not limit analysis to main.js.

Inspect:
- main.js
- runtime.js
- numeric Webpack chunks
- lazy-loaded bundles
- widgets
- source maps
- embedded Angular templates
- embedded component styles
- vendor bundles
- assets

Search for the following markers:

q-table-page
q-table-settings
columnsWithFilter
asyncOptions$
asyncCommand
custom-tags
isAddHidden
tableId
dataKey
participant-list
participantTypeId
partTagLinkList
partCurrentStateList
participantGroupList
relatedParticipantList

Search strings case-insensitively where appropriate.

MANDATORY:

Write and EXECUTE a local Node.js or Python script
that scans every original JavaScript file.

For each marker extract:

- filename
- occurrence count
- character offset
- surrounding code
- containing Webpack module ID, when identifiable

Do not print entire minified files into the context.

Extract relevant fragments into separate files.

Rank Webpack modules by the number of different
matching markers.

Prioritize modules containing combinations of:

columnsWithFilter + asyncCommand
columnsWithFilter + isAddHidden
custom-tags + badge
tableId + dataKey

Identify both:

A. The module that creates the participant configuration.
B. The module that consumes this configuration and
   renders the actual table.

These may be completely different Webpack modules.

Finding configuration definitions alone is insufficient.

==================================================
4. RECOVER ORIGINAL ANGULAR IVY IMPLEMENTATION
==================================================

Analyze the identified modules for Angular Ivy metadata:

ɵcmp
ɵfac
ɵprov
ɵmod
ɵɵdefineComponent
ɵɵelementStart
ɵɵelementEnd
ɵɵtemplate
ɵɵproperty
ɵɵlistener
ɵɵpipe
ɵɵpipeBind
ɵɵtextInterpolate

Also account for minified aliases of these functions.

Recover:

- component selector
- component inputs and outputs
- constructor dependencies
- original template structure
- embedded templates
- lifecycle hooks
- column rendering logic
- filter rendering logic
- pagination logic
- dictionary subscriptions
- toolbar logic
- row action logic
- component styles

Follow Webpack imports and exports to identify related
utilities, services, pipes and dependencies.

If source maps contain sourcesContent, extract original
source code before attempting manual reconstruction.

Inspect installed node_modules and tsconfig path aliases
for existing implementations of these features.

Do not assume q-table-page is the actual package name.

==================================================
5. IMPLEMENT A LOCAL REUSABLE TABLE COMPONENT
==================================================

If the original table implementation cannot be imported
from an existing compatible dependency, reconstruct
its required functionality as a local Angular component.

Suggested structure:

src/app/shared/components/q-table-page/
    q-table-page.component.ts
    q-table-page.component.html
    q-table-page.component.scss
    q-table-page.models.ts

Use the existing project conventions where appropriate.

The component must consume the ACTUAL existing
configuration object.

Do not replace existing configuration with invented
hardcoded column arrays.

Support:

- tableId
- dataKey
- isAddHidden
- buttons
- columnsWithFilter
- column.hidden
- column.type
- column.key
- column.isSort
- column.command
- column.asyncCommand
- filter.hidden
- filter.type
- filter.value
- asyncOptions$

Inspect actual callback signatures before invoking them.

Implement all rendering types discovered in the original
configuration and compiled application.

Support synchronous and asynchronous callbacks.

Support nested object paths and arrays.

Do not display raw numeric dictionary IDs when the
original application resolves them into labels.

Avoid repeated HTTP requests during change detection.
Avoid creating subscriptions inside template methods.
Ensure subscriptions are properly disposed.

==================================================
6. RESTORE DICTIONARY LOADING
==================================================

This is a HIGH PRIORITY task.

Trace every asyncOptions$ property back to its source.

For each BehaviorSubject and Observable determine:

- where it is declared;
- where it is initialized;
- where next() is called;
- what service populates it;
- which backend endpoint provides its values;
- what triggers the loading;
- whether it depends on another dictionary;
- whether its initialization is currently missing.

Inspect existing services, facades, resolvers,
NgRx effects, parent classes and local stubs.

Search for original backend calls related to:

- participant kinds
- participant types
- participant states
- participant statuses
- participant groups
- relation types
- tags
- States
- AvailableTransitions
- VersionSettings
- reference dictionaries

Examine the available HAR files and original bundles.

Restore the actual initialization sequence.

Do not invent endpoints.
Do not hardcode dictionary values.
Do not replace missing services with empty arrays.
Do not execute every endpoint unconditionally.
Avoid N+1 requests.

==================================================
7. RESTORE SERVER-SIDE PAGINATION
==================================================

The existing backend provides Spring-style pagination.

The current component already receives:

response.content
response.totalElements

The current table incorrectly behaves as a local
10-record table.

Inspect existing participant-list.component.html
for an external paginator before making changes.

Implement one consistent pagination mechanism.

Requirements:

- correct totalRecords
- correct current page
- correct page size
- correct first row offset
- working next page
- working previous page
- working page size selection
- server-side filtering
- server-side sorting where supported
- preserve current query parameters
- no duplicate initial requests
- no double client-side pagination

Verify page changes generate correct backend requests.

For example:

page=0&size=10
page=1&size=10
page=2&size=10

Preserve additional active filters such as
participantKind when required by the original behavior.

==================================================
8. RESTORE ORIGINAL VISUAL STRUCTURE
==================================================

The original application contains:

- blue header with title Участники
- filter panel ABOVE the table
- compact filter controls
- add button aligned to the right
- refresh button
- filter controls
- row selection
- participant icons
- status badges
- tags
- row action buttons
- total record counter
- paginator

Original visible columns include:

Вид
Тип
Номер
Наименование
ИНН
Дата регистрации/рождения
Место регистрации/рождения
Теги
Состояние

Respect original visibility conditions and saved
column settings if present.

Investigate whether tableId is used to load user-specific
column settings from local storage or backend.

Do not render all 25 configuration fields as visible
columns automatically.

Recover original SCSS and CSS from original bundles
where possible.

Do not create additional application navigation,
sidebars or QPART logos.

The surrounding navigation is provided by Q.Palette.

==================================================
9. INVESTIGATE PLACEHOLDER IMPLEMENTATIONS
==================================================

Inspect all files under src/stubs and actual TypeScript
module resolution.

Pay particular attention to:

src/stubs/diasoft/qwm-core-ui-lib.ts

Search for:

return of([])
return of(null)
return EMPTY
return []
return {}
TODO
FIXME
mock
placeholder
not implemented

Determine which stubs prevent original runtime behavior.

Recover required implementations from original bundles
or existing compatible local dependencies.

Do not modify unrelated dependencies.

==================================================
10. EXECUTION RULES
==================================================

You are an autonomous coding agent.

Do not stop after analysis.

Do not spend the entire task producing reports.

Do not ask for confirmation between phases.

Actually create scripts, execute them, inspect results,
edit source code, build and test.

If the original source is difficult to read,
write extraction and formatting scripts.

If a package is unavailable, investigate its compiled
implementation and reconstruct required functionality.

If one approach fails, continue with another.

Do not repeatedly investigate already resolved issues.

Do not waste time modifying IPage TypeScript interfaces.

Do not modify working bootstrap, angular.json,
webpack configuration or authentication unless a
specific proven defect requires it.

Do not modify qpart_old.

Do not expose tokens or personal data.

Do not execute destructive backend operations.

Do not commit or push changes.

Maintain a concise RESTORATION_PROGRESS.md file
so that work can continue after context compaction.

==================================================
11. ACCEPTANCE CRITERIA
==================================================

Before completing the task:

- Implement actual source code changes.
- Verify existing 10-row rendering is preserved.
- Verify pagination uses backend totalElements.
- Verify original dictionary loading is implemented.
- Verify nested column callbacks are used correctly.
- Verify visible columns respect configuration.
- Verify filter panel functionality.
- Verify missing API calls against original evidence.
- Run Angular build.
- Run relevant regression tests.
- Execute git diff --stat.
- Review actual modified source files.

If runtime browser verification is unavailable,
add temporary diagnostics that show only:

- loaded record counts
- total records
- loaded dictionary counts
- visible column keys
- executed API endpoint paths
- pagination state

Do not log sensitive values.

Do not claim that functionality works without evidence.

Your final response must contain concrete changes,
identified root causes, verification results and
remaining limitations.

START NOW.

Your FIRST action must be the recursive analysis of
qpart_old for modules that CONSUME columnsWithFilter,
asyncCommand and asyncOptions$.

Then proceed directly to implementation.





 















@Query(
        value = "SELECT COALESCE(SUM(CASE " +
                "WHEN ent.operationname = 'ВС' THEN " +
                "CAST(ent.operationparamsoutput ->> 'totalTransferredParticipant' AS NUMERIC) " +
                "WHEN ent.operationname = 'ЕВ' THEN " +
                "CAST(ent.operationresult ->> 'paymentAmount' AS NUMERIC) " +
                "END), 0) " +
                "FROM qprot_operationprotocol ent " +
                "WHERE ent.operationname = :operationName " +
                "AND ( " +
                "    (ent.operationname = 'ВС' " +
                "     AND ent.operationresult ->> 'contractNumber' = :fieldValue) " +
                "    OR " +
                "    (ent.operationname = 'ЕВ' " +
                "     AND ent.operationresult ->> 'agreementNumber' = :fieldValue) " +
                ")",
        nativeQuery = true
)
BigDecimal findSumByAgreementNumberInOperationResultAndOperationName(
        @Param("fieldValue") String fieldValue,
        @Param("operationName") String operationName
);


SELECT
    operationname,
    startdate,
    operationresult ->> 'agreementNumber' AS agreement_number,
    operationresult ->> 'accountId' AS account_id,
    operationresult ->> 'pensionFundAgreementId' AS agreement_id,
    operationresult ->> 'pensionApplicationId' AS application_id,
    operationresult ->> 'calculationNumber' AS calculation_number,
    operationresult ->> 'paymentAmount' AS payment_amount,
    operationresult ->> 'amountOfFunds' AS amount_of_funds,
    operationresult
FROM qapcagentnpf.qprot_operationprotocol
WHERE operationresult ->> 'agreementNumber'
      = 'L01-1001-200005708'
ORDER BY startdate DESC;


public ReturnReasonDto getReturnReasonDtoIfOperProtocolExistNew(
        PensionFundAgreementEntity pensionFundAgreement,
        Long accountId) {

    Optional<AgreementEntity> agreementEntity =
            this.agreementCustomRepository.findById(
                    pensionFundAgreement.getServiceAgreements()
            );

    if (agreementEntity.isEmpty()) {
        return null;
    }

    String agreementNumber = agreementEntity.get().getNumber();

    BigDecimal balance = pensionOperationCustomService
            .getAccountBalance(
                    null,
                    null,
                    null,
                    String.valueOf(accountId)
            )
            .getSum();

    ReturnReasonDtoList returnReasonDtoList =
            this.qcppstatementService.getReturnReason();

    BigDecimal redemptionAmount = operationProtocolCustomRepository
            .findSumByAgreementNumberInOperationResultAndOperationName(
                    agreementNumber,
                    "ВС"
            );

    List<DecisionNpfDTO> decisionList = pensionApPassingPaymentsRestService
            .getDecisionByPensionFundAgreement(
                    pensionFundAgreement.getPensionFundAgreementId()
            );

    Objects.requireNonNull(
            decisionList,
            "Не получен список решений на выплату"
    );

    Objects.requireNonNull(
            balance,
            "Не получен баланс счета"
    );

    log.info("Проверка решений: pensionFundAgreementId={}, accountId={}, " +
                    "balance={}, redemptionAmount={}, decisionsCount={}",
            pensionFundAgreement.getPensionFundAgreementId(),
            accountId,
            balance,
            redemptionAmount,
            decisionList.size());

    // Выплата окончена — возврат
    boolean declineProcess = decisionList.stream()
            .map(DecisionNpfDTO::getDecisionStatus)
            .filter(Objects::nonNull)
            .anyMatch(STATUSES_FOR_DECLINE_PROCESSING::contains);

    if (declineProcess) {
        log.info("Найдено решение в статусе Выплата окончена, " +
                        "pensionFundAgreementId={}",
                pensionFundAgreement.getPensionFundAgreementId());

        return this.getReturnReasonDto(
                returnReasonDtoList,
                "Есть решение на выплату"
        );
    }

    // Решений нет либо все решения отозваны,
    // отменены или имеют статус Отказано
    boolean canProcess = decisionList.isEmpty()
            || decisionList.stream()
                    .map(DecisionNpfDTO::getDecisionStatus)
                    .allMatch(status -> status != null
                            && STATUSES_FOR_CONTINUE_PROCESSING.contains(status));

    if (canProcess) {
        log.info("Проверка расчетов ВС: accountId={}, " +
                        "redemptionAmount={}, balance={}",
                accountId,
                redemptionAmount,
                balance);

        if (redemptionAmount != null
                && redemptionAmount.signum() > 0
                && redemptionAmount.compareTo(balance) == 0) {

            return this.getReturnReasonDto(
                    returnReasonDtoList,
                    "Найден расчет выкупной суммы"
            );
        }

        return null;
    }

    // Положительные решения в статусах NOT IN (3, 8, 9, 11)
    List<DecisionNpfDTO> positiveDecisions = decisionList.stream()
            .filter(d -> d.getDecisionStatus() != null)
            .filter(d -> !STATUSES_FOR_EV.contains(d.getDecisionStatus()))
            .collect(Collectors.toList());

    // Отбираем решения ЕВ: основное решение и доплата
    List<DecisionNpfDTO> evDecisions = positiveDecisions.stream()
            .filter(d -> d.getKindOfDecision() != null)
            .filter(d -> EV_DECISION_TYPES.contains(d.getKindOfDecision()))
            .collect(Collectors.toList());

    // Определяем наличие решений ППВ и СПВ
    boolean hasPeriodicDecision = positiveDecisions.stream()
            .map(DecisionNpfDTO::getKindOfDecision)
            .filter(Objects::nonNull)
            .anyMatch(PERIODIC_DECISION_TYPES::contains);

    // ППВ, СПВ — продолжаем обработку взноса
    if (evDecisions.isEmpty() && hasPeriodicDecision) {
        log.info("Найдено решение ППВ/СПВ, продолжаем обработку, " +
                        "pensionFundAgreementId={}",
                pensionFundAgreement.getPensionFundAgreementId());

        return null;
    }

    if (evDecisions.isEmpty()) {
        throw new IllegalStateException(
                "Не удалось определить тип или статус решения по договору "
                        + pensionFundAgreement.getPensionFundAgreementId()
        );
    }

    // Суммируем положительные решения ЕВ
    BigDecimal evDecisionsSum = evDecisions.stream()
            .map(DecisionNpfDTO::getPaymentAmount)
            .map(amount -> Objects.requireNonNull(
                    amount,
                    "Не указана сумма решения ЕВ"
            ))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    log.info("Проверка суммы решений ЕВ: accountId={}, " +
                    "evDecisionsSum={}, balance={}",
            accountId,
            evDecisionsSum,
            balance);

    // Первая проверка TO BE:
    // сумма положительных решений ЕВ равна остатку на счете
    if (evDecisionsSum.signum() > 0
            && evDecisionsSum.compareTo(balance) == 0) {

        log.info("Сумма решений ЕВ равна остатку на счете, " +
                        "возврат взноса, accountId={}",
                accountId);

        return this.getReturnReasonDto(
                returnReasonDtoList,
                "Есть решение на выплату"
        );
    }

    // Если сумма решений не равна остатку,
    // дополнительно получаем сумму расчетов ЕВ
    BigDecimal oneTimeAmount = operationProtocolCustomRepository
            .findSumByAgreementNumberInOperationResultAndOperationName(
                    agreementNumber,
                    OP_EV
            );

    Objects.requireNonNull(
            oneTimeAmount,
            "Не получена сумма расчетов ЕВ"
    );

    BigDecimal totalEvAmount = evDecisionsSum.add(oneTimeAmount);

    log.info("Проверка решений и расчетов ЕВ: accountId={}, " +
                    "evDecisionsSum={}, oneTimeAmount={}, " +
                    "totalEvAmount={}, balance={}",
            accountId,
            evDecisionsSum,
            oneTimeAmount,
            totalEvAmount,
            balance);

    // Вторая проверка TO BE:
    // сумма положительных решений и расчетов ЕВ
    // равна остатку на счете
    if (totalEvAmount.signum() > 0
            && totalEvAmount.compareTo(balance) == 0) {

        log.info("Сумма решений и расчетов ЕВ равна остатку " +
                        "на счете, возврат взноса, accountId={}",
                accountId);

        return this.getReturnReasonDto(
                returnReasonDtoList,
                "Найден расчет единовременной выплаты"
        );
    }

    // Проверка пройдена, продолжаем обработку взноса
    log.info("Проверка наличия расчетов пройдена успешно, " +
                    "pensionFundAgreementId={}, accountId={}",
            pensionFundAgreement.getPensionFundAgreementId(),
            accountId);

    return null;
}




You are a senior Angular engineer specializing in reverse
engineering, Webpack bundles, Angular Ivy, RxJS, PrimeNG
and enterprise microfrontend architecture.

You are working in autonomous implementation mode.

Your previous attempt FAILED.

The application still displays only one participant,
pagination is broken, most backend requests are missing,
and the UI does not match the original application.

Changing TypeScript interfaces did not solve anything.

DO NOT repeat your previous analysis.
DO NOT assume that the current implementation is correct.
DO NOT stop after generating documentation.
DO NOT stop after successful compilation.
DO NOT provide theoretical recommendations instead of
implementing fixes.

You have permission to inspect the entire project,
create local analysis scripts, modify application source
files, execute builds and run tests.

Continue working autonomously until you have exhausted
all available investigation and implementation options.

==================================================
PRIMARY OBJECTIVE
==================================================

Restore the original QPART Angular microfrontend from
the compiled application located in qpart_old.

The original compiled application is the primary
source of truth.

The current src directory is an incomplete reconstruction
and may contain incorrect assumptions, invented components,
incorrect DTOs, incorrect services and incomplete logic.

You are allowed to replace incorrectly reconstructed
implementations with implementations recovered from
the original application.

Preserve unrelated user changes.

==================================================
PHASE 1 — COMPLETE PROJECT INVENTORY
==================================================

Recursively inspect the entire project.

Locate:

- qpart_old
- all original JavaScript bundles
- all numeric Webpack chunks
- all lazy-loaded modules
- all source maps
- original CSS files
- original assets
- original configuration files
- HAR files
- reconstructed Angular source files
- existing reverse engineering scripts
- local @diasoft libraries
- local stub implementations
- tsconfig path aliases

Print actual file counts and sizes.

Do not assume main.js contains the entire application.

Do not skip large files because they exceed your context
window. Write local scripts to process them incrementally.

Never modify qpart_old.

==================================================
PHASE 2 — AUTOMATED SOURCE RECOVERY
==================================================

Create and execute local analysis scripts.

Use Python, Node.js, TypeScript Compiler API, Babel,
Acorn or other locally available tools.

Do not depend on external internet access.

Recursively process every .js.map file.

Extract sourcesContent when available.

Reconstruct the original directory structure inside:

reverse_engineering/recovered_sources/

Recover as much original code as possible:

- TypeScript
- Angular templates
- SCSS
- HTML
- services
- DTOs
- routing modules
- interceptors
- validators
- components
- pipes
- directives

For JavaScript bundles without source maps:

1. Beautify the original JavaScript.
2. Identify Webpack module boundaries.
3. Extract individual Webpack modules.
4. Identify module dependencies.
5. Associate module IDs with their exports.
6. Reconstruct the dependency graph.
7. Identify lazy-loaded entry points.
8. Resolve dynamic imports.

Save extracted modules into:

reverse_engineering/webpack_modules/

Do not stop after extraction.
Use the recovered information to implement fixes.

==================================================
PHASE 3 — FIND THE ACTUAL ORIGINAL COMPONENT
==================================================

Locate the original implementation of participant-list.

Search ALL bundles and extracted modules for:

participant-list
participant-add
participant-view
participant-edit
participants/composite
getCompositeParticipants
getParticipants
participantId
participantName
participantNumber
participantKind
participantTaxCode
participantBrief
participantStatus
participantTypeId
participantStateAffiliationList
foundationDate
foundationPlace
qpartparticipant

Also search for Russian UI labels and translation keys.

Pay special attention to numeric chunks previously
observed in the original application:

5144.js
117.js
6116.js

Do not assume these are the only relevant chunks.

Locate Angular Ivy metadata:

ɵcmp
ɵfac
ɵmod
ɵinj
ɵprov
ɵɵdefineComponent
ɵɵdefineInjectable
ɵɵelementStart
ɵɵtemplate
ɵɵproperty
ɵɵlistener

Recover the original component template, dependencies,
event handlers, bindings and lifecycle hooks.

Trace the original route configuration to the actual
component rendered by participant-list.

Identify whether the reconstructed component is really
equivalent to the original component.

If the current implementation is invented or simplified,
replace it with an evidence-based reconstruction.

==================================================
PHASE 4 — COMPLETE BACKEND API DISCOVERY
==================================================

Do not limit your investigation to the currently
implemented participants/composite endpoint.

Create and execute a script that scans ALL original
Webpack modules for:

- HTTP GET
- HTTP POST
- HTTP PUT
- HTTP PATCH
- HTTP DELETE
- HttpClient.request
- QUrlService
- apiBaseUrl
- serviceName
- endpoint fragments
- dynamically constructed URLs
- API wrapper services

Find every backend interaction associated with
the Participants feature.

Include:

- participant list
- participant composite data
- participant details
- participant states
- participant types
- participant kinds
- tags
- reference dictionaries
- available transitions
- permissions
- version settings
- addresses
- documents
- related participants
- filters
- autocomplete
- lookup services
- create operations
- update operations

Only implement operations supported by evidence
from the original application.

For each discovered endpoint, trace:

1. Original Webpack module ID.
2. Original service method.
3. Calling component.
4. Triggering lifecycle hook or user action.
5. HTTP method.
6. URL construction.
7. Query parameters.
8. Request DTO.
9. Response DTO.
10. Response transformation.
11. UI binding.
12. Error handling.

Do not merely produce an endpoint list.

Implement missing services and connect them to the
correct components and events.

==================================================
PHASE 5 — HAR ANALYSIS
==================================================

Locate all HAR files recursively.

Parse them programmatically.

Verify:

- actual number of entries;
- actual number of business API requests;
- unique endpoints;
- HTTP methods;
- query parameters;
- response structures;
- response content array lengths;
- pagination metadata;
- initiator stack traces;
- request execution order.

Check whether the HAR files contain the original
application or the reconstructed application.

Compare their file hashes and request inventories.

If both HAR files contain the same application,
explicitly report it and continue reverse engineering
the original JavaScript.

Do not stop because HAR files are incomplete.

Do not treat matching response structures as proof
that the business logic is correct.

Never expose authorization tokens, cookies or personal
data in generated reports or logs.

Never replay captured write operations.

==================================================
PHASE 6 — INVESTIGATE ALL STUBS AND PLACEHOLDERS
==================================================

This phase is MANDATORY.

The reconstructed project may contain fake
implementations created during previous recovery attempts.

Recursively inspect:

- src/stubs/
- src/app/
- src/shared/
- projects/
- tsconfig.json
- tsconfig.app.json
- package.json

Search for:

stub
mock
placeholder
TODO
FIXME
temporary
not implemented
return of([])
return of(null)
return EMPTY
return {}
return []
throw new Error
catchError
content[0]
slice(0, 1)
take(1)
Array.find
hardcoded data

Pay special attention to:

@diasoft/qwm-core-ui-lib
@diasoft/qpalette-visual
@diasoft/qpalette-core
@diasoft/qpalette-urls

Determine which dependencies are real installed libraries
and which are locally reconstructed stubs.

Inspect actual TypeScript module resolution.

Check whether tsconfig paths redirect real dependencies
to incomplete local implementations.

For every stub:

- identify its original responsibility;
- find original implementation in compiled bundles;
- determine whether it affects runtime behavior;
- restore missing behavior;
- replace it with a compatible real dependency
  if already available locally.

Do not blindly remove stubs without implementing
their required functionality.

==================================================
PHASE 7 — FIX THE SINGLE ROW BUG
==================================================

Current symptoms:

Backend request:

GET /api/qpartparticipant/qpartparticipant/participants/composite?page=0&size=10

HTTP 200.

The UI displays:

Total records: approximately 43000.
Visible participants: 1.
Paginator: 0-0 of 0.

This is a critical functional defect.

Trace the complete runtime data flow.

Instrument the application with temporary diagnostic
logging at EVERY transformation boundary.

Use the prefix [QPART-DEBUG].

Log only counts, object keys and pagination metadata.
Do not log personal data or authorization headers.

Required diagnostics:

1. Raw HTTP response keys.
2. Raw response.content.length.
3. Raw response.totalElements.
4. Raw response.numberOfElements.
5. Raw response.size.
6. Raw response.number.
7. Array length after service transformation.
8. Array length after RxJS operators.
9. Array length after DTO mapping.
10. Array length inside component subscription.
11. Array length before assigning table data.
12. Array length after assigning table data.
13. Actual p-table value length.
14. Actual paginator totalRecords.
15. Actual first and rows values.
16. Number of rendered data rows.
17. Runtime exceptions during row rendering.

Check whether data is being overwritten by another
subscription or initialization method.

Inspect:

- nested composite DTOs;
- incorrect response unwrapping;
- content[0];
- accidental array flattening;
- incorrect destructuring;
- duplicate API subscriptions;
- client-side pagination applied to server-side pages;
- lazy loading;
- incorrect dataKey;
- incorrect trackBy;
- duplicate or undefined row IDs;
- incorrect table bindings;
- incorrect paginator bindings;
- multiple independent counters;
- CSS hiding table rows;
- filters applied by default;
- virtual scrolling;
- OnPush change detection;
- template exceptions;
- null property access;
- missing dictionaries;
- incorrect date formatting;
- runtime errors in custom pipes.

Do not assume a cause without evidence.

Find exactly where ten records become one record,
if the backend actually returns ten records.

If the backend itself returns one record, determine
why by comparing the original request parameters,
endpoint and headers.

Fix the root cause.

==================================================
PHASE 8 — RESTORE ORIGINAL UI
==================================================

The current UI does not match the original.

Original interface contains:

- Blue header "Участники".
- Filter panel above the table.
- Add button on the right.
- Refresh button.
- Filter controls.
- Row selection.
- Participant icons.
- Sortable columns.
- Row actions.
- Pagination.
- Total record count.

Original columns include:

Вид
Тип
Номер
Наименование
ИНН
Дата регистрации/рождения
Место регистрации/рождения
Теги
Состояние

Recover the actual template from original Angular
compiled templates and original styles.

Do not design your own alternative interface.

Restore original layout, component hierarchy,
filter behavior, column order and actions.

Check whether styles are embedded in Angular Ivy
component metadata or loaded separately.

Remember that the Q.Palette host currently loads
the local application through main.js replacement.

Verify that required styles are actually available
when running inside the host.

==================================================
PHASE 9 — FUNCTIONAL VERIFICATION
==================================================

Run the Angular build.

Run available unit tests.

Create focused regression tests for:

- response mapping;
- loading ten participants;
- totalRecords binding;
- server-side pagination;
- switching pages;
- filtering;
- sorting;
- empty result handling;
- nested composite DTO handling.

Use synthetic fixtures matching the confirmed API
schema for automated tests only.

Do not use synthetic data in production application code.

If browser automation is available, use it to inspect
the actual rendered DOM, network requests and console.

If the corporate Q.Palette environment cannot be
accessed, perform all possible local tests and leave
temporary runtime diagnostics for manual verification.

Do not claim browser verification if it was not performed.

==================================================
AUTONOMOUS EXECUTION RULES
==================================================

Work continuously.

Do not ask me whether you should proceed with the
next phase.

Do not finish after completing only one phase.

Do not repeatedly inspect the same few files.

Do not spend the entire task writing documentation.

Do not explain what you would do.
Actually execute it.

If one investigation approach fails, use another.

If a file is too large, process it with scripts.

If source maps are missing, analyze compiled modules.

If HAR is incomplete, analyze original bundles.

If a dependency is missing, inspect its original
compiled implementation.

If a test fails, diagnose it, fix it and rerun it.

If context becomes limited, maintain a concise
progress file named RESTORATION_PROGRESS.md containing
completed tasks, discovered evidence and remaining work.

Continue from this file on subsequent iterations.

Preserve the currently working Q.Palette bootstrap,
proxy integration and existing build configuration
unless evidence demonstrates that changes are necessary.

Do not modify backend services.
Do not execute destructive API operations.
Do not commit or push changes.

==================================================
FINAL ACCEPTANCE CRITERIA
==================================================

The task is NOT complete until:

1. The original participant-list implementation
   has been located or its absence documented
   with concrete evidence.

2. Original Webpack chunks have been analyzed.

3. All relevant API interactions have been identified
   to the extent supported by available evidence.

4. Missing initialization logic has been implemented.

5. The single-row issue has been investigated
   through actual data-flow diagnostics.

6. Pagination counters are consistent.

7. Original UI structure has been restored to the
   extent supported by recovered code.

8. The application builds successfully.

9. Regression tests have been executed.

10. Remaining limitations are explicitly identified.

Before finishing, execute git diff --stat and inspect
your actual source code changes.

Your final response must contain:

- Files actually modified.
- Root causes proven by evidence.
- Original Webpack modules analyzed.
- API endpoints discovered.
- API endpoints implemented.
- Remaining missing functionality.
- Build results.
- Test results.
- Runtime verification results.

Start now by inventorying the original compiled
application and inspecting all runtime stubs.

Proceed through every phase without waiting for
additional confirmation.





<dependencyManagement>
        <dependencies>
            <!-- gRPC и Protobuf. Явная запись для транспорта заменяет старое закрепление 1.50.1. -->
            <dependency>
                <groupId>io.grpc</groupId>
                <artifactId>grpc-bom</artifactId>
                <version>${reports.grpc.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>com.google.protobuf</groupId>
                <artifactId>protobuf-bom</artifactId>
                <version>3.25.9</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>io.grpc</groupId>
                <artifactId>grpc-netty-shaded</artifactId>
                <version>${reports.grpc.version}</version>
            </dependency>
            <dependency>
                <groupId>io.perfmark</groupId>
                <artifactId>perfmark-api</artifactId>
                <version>0.26.0</version>
            </dependency>
            <dependency>
                <groupId>com.google.j2objc</groupId>
                <artifactId>j2objc-annotations</artifactId>
                <version>3.0.0</version>
            </dependency>
            <dependency>
                <groupId>com.google.guava</groupId>
                <artifactId>guava</artifactId>
                <version>33.4.8-jre</version>
            </dependency>
            <dependency>
                <groupId>com.google.errorprone</groupId>
                <artifactId>error_prone_annotations</artifactId>
                <version>2.36.0</version>
            </dependency>
            <dependency>
                <groupId>org.checkerframework</groupId>
                <artifactId>checker-qual</artifactId>
                <version>3.54.0</version>
            </dependency>
            <dependency>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>animal-sniffer-annotations</artifactId>
                <version>1.24</version>
            </dependency>
            <!-- Генерация отчётов. Используйте только один провайдер JAXB в прямых зависимостях. -->
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-core</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-export-fo</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-JAXB-ReferenceImpl</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-JAXB-MOXy</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-openxml-objects</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-openxml-objects-pml</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.docx4j</groupId>
                <artifactId>docx4j-openxml-objects-sml</artifactId>
                <version>${reports.docx4j.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.pdfbox</groupId>
                <artifactId>pdfbox</artifactId>
                <version>${reports.pdfbox.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.pdfbox</groupId>
                <artifactId>pdfbox-io</artifactId>
                <version>${reports.pdfbox.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.pdfbox</groupId>
                <artifactId>fontbox</artifactId>
                <version>${reports.pdfbox.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>fop</artifactId>
                <version>${reports.xmlgraphics.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>fop-core</artifactId>
                <version>${reports.xmlgraphics.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>fop-util</artifactId>
                <version>${reports.xmlgraphics.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>fop-events</artifactId>
                <version>${reports.xmlgraphics.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>xmlgraphics-commons</artifactId>
                <version>${reports.xmlgraphics.version}</version>
            </dependency>
            <!-- Batik. Не добавляйте эти модули в обычные dependencies, если они там отсутствуют. -->
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-anim</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-awt-util</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-bridge</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-codec</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-constants</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-css</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-dom</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-ext</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-extension</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-gvt</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-i18n</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-parser</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-script</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-shared-resources</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-svg-dom</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-svggen</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-transcoder</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-util</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <dependency>
                <groupId>org.apache.xmlgraphics</groupId>
                <artifactId>batik-xml</artifactId>
                <version>${reports.batik.version}</version>
            </dependency>
            <!-- Commons и вспомогательные зависимости -->
            <dependency>
                <groupId>commons-io</groupId>
                <artifactId>commons-io</artifactId>
                <version>2.22.0</version>
            </dependency>
            <dependency>
                <groupId>commons-codec</groupId>
                <artifactId>commons-codec</artifactId>
                <version>1.22.0</version>
            </dependency>
            <dependency>
                <groupId>commons-logging</groupId>
                <artifactId>commons-logging</artifactId>
                <version>1.3.5</version>
            </dependency>
            <dependency>
                <groupId>org.apache.commons</groupId>
                <artifactId>commons-collections4</artifactId>
                <version>4.5.0</version>
            </dependency>
            <dependency>
                <groupId>org.apache.commons</groupId>
                <artifactId>commons-compress</artifactId>
                <version>1.28.0</version>
            </dependency>
            <dependency>
                <groupId>org.apache.commons</groupId>
                <artifactId>commons-lang3</artifactId>
                <version>3.20.0</version>
            </dependency>
            <dependency>
                <groupId>com.zaxxer</groupId>
                <artifactId>SparseBitSet</artifactId>
                <version>1.3</version>
            </dependency>
            <dependency>
                <groupId>net.java.dev.jna</groupId>
                <artifactId>jna</artifactId>
                <version>5.13.0</version>
            </dependency>
            <dependency>
                <groupId>org.jetbrains</groupId>
                <artifactId>annotations</artifactId>
                <version>24.1.0</version>
            </dependency>
            <dependency>
                <groupId>org.bouncycastle</groupId>
                <artifactId>bcprov-jdk18on</artifactId>
                <version>1.78</version>
            </dependency>
        </dependencies>
    </dependencyManagement>



Найдена ошибка формирования URL запросов к backend.

Сейчас восстановленное приложение отправляет запрос:

GET /qpartparticipant//participants/composite...

Получает 404 и HTML вместо JSON.

В оригинальном рабочем приложении через DevTools
найден успешный запрос:

GET /api/qpartparticipant/qpartparticipant/participants?page=1&size=1

Status 200 OK
Content-Type: application/json
Authorization: Bearer <token>
Accept-Language: ru

Backend возвращает JSON с массивом content.

Необходимо:

1. Найти все места формирования URL для сервиса
qpartparticipant.

2. Исправить базовый путь сервиса:
/api/qpartparticipant/qpartparticipant

3. Изучить оригинальные JS-файлы в qpart_old.
Найти методы getParticipants и getCompositeParticipants.
Определить, какой из них действительно используется
для загрузки основной таблицы participant-list.

4. Сохранить оригинальные endpoint, HTTP-методы,
параметры пагинации, сортировки и фильтрации.

5. Проверить использование QUrlService и
QCoreService.config.apiBaseUrl.

6. Восстановить корректное добавление Authorization
через штатный механизм Q.Palette.
Не хардкодить JWT и домен стенда.

7. Проверить DTO и привязку полей:
participantId
participantName
participantNumber
participantTaxCode
participantKind
participantBrief
foundationDate
foundationPlace
participantTypeId
participantStatus

8. Получать данные из response.content.
Проверить структуру метаданных пагинации.

9. Не изменять работающий bootstrap, angular.json,
webpack и маршрутизацию приложения.

10. Не создавать mock-данные и не подавлять ошибки.

Внести исправления непосредственно в проект.




<dependencyManagement>
    <dependencies>

        <!-- gRPC -->
        <dependency>
            <groupId>io.grpc</groupId>
            <artifactId>grpc-bom</artifactId>
            <version>1.63.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>

        <!-- Protobuf -->
        <dependency>
            <groupId>com.google.protobuf</groupId>
            <artifactId>protobuf-bom</artifactId>
            <version>3.25.9</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>

        <!-- Google -->
        <dependency>
            <groupId>com.google.guava</groupId>
            <artifactId>guava</artifactId>
            <version>33.4.8-jre</version>
        </dependency>

        <dependency>
            <groupId>com.google.errorprone</groupId>
            <artifactId>error_prone_annotations</artifactId>
            <version>2.36.0</version>
        </dependency>

        <dependency>
            <groupId>org.checkerframework</groupId>
            <artifactId>checker-qual</artifactId>
            <version>3.49.2</version>
        </dependency>

        <dependency>
            <groupId>org.codehaus.mojo</groupId>
            <artifactId>animal-sniffer-annotations</artifactId>
            <version>1.24</version>
        </dependency>

        <!-- Apache Commons -->
        <dependency>
            <groupId>commons-io</groupId>
            <artifactId>commons-io</artifactId>
            <version>2.18.0</version>
        </dependency>

        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-collections4</artifactId>
            <version>4.4</version>
        </dependency>

        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-compress</artifactId>
            <version>1.27.1</version>
        </dependency>

        <!-- Apache POI -->
        <dependency>
            <groupId>com.zaxxer</groupId>
            <artifactId>SparseBitSet</artifactId>
            <version>1.3</version>
        </dependency>

        <!-- Other -->
        <dependency>
            <groupId>net.java.dev.jna</groupId>
            <artifactId>jna</artifactId>
            <version>5.13.0</version>
        </dependency>

        <dependency>
            <groupId>org.jetbrains</groupId>
            <artifactId>annotations</artifactId>
            <version>24.1.0</version>
        </dependency>

    </dependencies>
</dependencyManagement>





Микрофронтенд теперь успешно запускается внутри Q.Palette
через подмену main.js. Однако отображаемый интерфейс
не соответствует оригинальному приложению.

КРИТИЧЕСКИ ВАЖНО:
Не переделывай работающий механизм bootstrap,
QWebComponentModule.doBootstrap, webpack и angular.json
без доказанной необходимости.

Текущий результат восстановления неправильный.

Сейчас открывается:
/interface/qpartui/qpart-1/participants

Оригинальный маршрут:
/interface/qpartui/qpart-1/participant-list?page=0&size=10

Сейчас отображается упрощенная таблица с колонками:
- Код
- Название
- Тип
- Родитель
- Статус

Такой таблицы в оригинальном приложении нет.

Твоя задача — восстановить оригинальную реализацию
раздела Участники из скомпилированного приложения
в директории qpart_old.

1. Проанализируй ВСЕ оригинальные JS-файлы, включая
main.js, числовые chunks, lazy-loaded modules,
widgets и source maps.

2. Найди оригинальную реализацию по строкам:
- participant-list
- ParticipantListComponent
- participant-add
- participant-view
- participant-edit
- qpartparticipant
- Дата регистрации/рождения
- Место регистрации/рождения
- Наименование
- ИНН
- Состояние

3. Проверь, не существует ли уже восстановленный
оригинальный компонент в текущем проекте, который
просто не подключен к маршрутизации.

4. Проанализируй текущие ParticipantsComponent,
AppComponent, AppRoutingModule и их шаблоны.

Удали искусственно созданную шапку QPART,
вложенное боковое меню и прочие элементы навигации,
которых нет в оригинальном микрофронтенде.
Внешнюю навигацию обеспечивает Q.Palette.

5. Восстанови оригинальную маршрутизацию.
Основной маршрут participant-list.
Поддерживай query parameters page и size.
Не перенаправляй participant-list на participants.

6. Восстанови оригинальную таблицу со следующими
колонками:
- Выбор записи
- Иконка участника
- Вид
- Тип
- Номер
- Наименование
- ИНН
- Дата регистрации/рождения
- Место регистрации/рождения
- Теги
- Состояние
- Действия

7. Восстанови панель фильтров:
- Вид
- Тип
- Номер
- Наименование
- ИНН
- Дата регистрации/рождения
- Место регистрации/рождения
- Состояние
- Теги
- Группа участников

Восстанови кнопку Добавить, обновление,
сброс фильтров, сортировку, пагинацию,
количество записей и действия над строками.

8. Найди оригинальную логику обращения к backend.
Восстанови точные HTTP-методы, endpoint,
request body, query parameters, заголовки,
структуру DTO и обработку ответа.

Проверь использование QUrlService, Participant,
QCoreService.config.apiBaseUrl, авторизации
и HTTP interceptors.

Не придумывай адреса API.
Не используй mock-данные.
Не подменяй ошибки пустыми массивами.
Не скрывай ошибки HTTP через catchError(() => of([])).

9. Проверь оригинальные Angular compiled templates,
ɵcmp, ɵfac, ɵmod и извлеки из них структуру
компонентов, bindings, обработчики событий,
стили и зависимости.

Если source maps содержат sourcesContent,
используй оригинальные исходники приоритетно.

10. Восстанови оригинальные компоненты просмотра,
создания и редактирования участников и переходы
между ними.

Не создавай новый дизайн по своему усмотрению.
Не упрощай существующую бизнес-логику.
Не заменяй оригинальные компоненты заглушками.

Цель — максимально точное восстановление оригинального
приложения из qpart_old, визуально и функционально.

Вноси изменения непосредственно в проект qpartui.
После изменений выполни сборку и исправь ошибки.

В конце предоставь отчет:
- какой компонент отображался раньше;
- какой компонент должен отображаться;
- где найден оригинальный код;
- какие API вызывает оригинал;
- какие API вызывает восстановленное приложение;
- какие файлы изменены;
- что осталось невосстановленным.

Успешная компиляция сама по себе не означает
успешное восстановление функциональности.










  bootstrap: []
})
export class AppModule implements DoBootstrap {

  constructor(
    private readonly injector: Injector,
    private readonly router: Router,
    private readonly applicationRef: ApplicationRef,
    private readonly primeConfig: PrimeNGConfig
  ) {
    this.primeConfig.ripple = true;
    this.primeConfig.setTranslation(TRANSLATION);
  }

  ngDoBootstrap(): void {
    console.log('[QPART] ngDoBootstrap started');

    QWebComponentModule.doBootstrap({
      injector: this.injector,
      router: this.router,
      applicationRef: this.applicationRef,
      component: AppComponent
    });

    console.log('[QPART] doBootstrap returned');
  }
}




The previous changes did not solve the problem.

The actual Q.Palette application still displays an
infinite loading spinner.

The local application at localhost:4200/participants
displays only the title "Участники" and an empty page.

The reconstruction is still incomplete.

I have inspected your modified angular.json and compared
it with example_angular.json.

The configurations are still structurally different.

You must now perform a complete infrastructure migration
using the working reference project as the foundation.

============================================================
TASK 1. REBUILD ANGULAR.JSON FROM THE WORKING REFERENCE
============================================================

Use example_angular.json as the BASE TEMPLATE for
the new angular.json.

Start with a complete copy of example_angular.json
in memory and adapt it to qpartui.

Do not selectively copy several configuration properties
into the existing generated angular.json.

Preserve the complete working infrastructure pattern
of the reference project.

Adapt:

- Project name
- Source root
- Output directories
- Application prefix
- Build targets
- Serve targets
- Webpack configuration
- Production configuration
- Development configuration
- Widget build configurations
- Widget serve configurations
- Asset mappings
- Styles
- Corporate library resources
- TypeScript configurations
- Environment replacements

Replace all reference project identifiers with qpartui
where appropriate.

Remove unrelated reference business configurations.

Preserve existing qpart-specific infrastructure where
required by verified dependencies.

Every structural difference from example_angular.json
must have a technical justification.

============================================================
TASK 2. RESTORE THE ORIGINAL WIDGET BUILD ARCHITECTURE
============================================================

The reference project defines widgets inside:

projects.<project>.architect.build.configurations

AND:

projects.<project>.architect.serve.configurations

Implement the same architecture for qpartui.

Recursively inspect qpart_old/widgets/.

For EVERY independently compiled original widget,
create the corresponding source structure.

Expected pattern:

src/app/widgets/<original-widget-name>/
    main.ts
    tsconfig.app.json
    components/
    services/

Adapt the internal structure according to recovered
original sources.

Known original widgets include:

- participant-custom-lookup
- participant-list-lookup
- participant-lookup
- participant-payment-detail-lookup
- participant-view-widget
- participant-widget
- participant-widget-with-save

Discover all additional original widgets automatically.

For each widget create a build configuration matching
the reference project.

Example:

"participant-widget": {
    "assets": [],
    "main": "src/app/widgets/participant-widget/main.ts",
    "tsConfig": "src/app/widgets/participant-widget/tsconfig.app.json",
    "outputPath": "dist/widgets/participant-widget"
}

Create corresponding serve configurations:

"participant-widget": {
    "buildTarget": "qpartui:build:participant-widget",
    "extraWebpackConfig": "webpack.config.js"
}

Follow the actual reference configuration and installed
builder schemas.

Every referenced file must exist and contain a real
implementation.

Recover original widget implementations from qpart_old
source maps and JavaScript bundles.

Do not create empty components or placeholder widgets.

Do not assume that qpart-ui-lib replaces independently
compiled widgets.

Investigate whether qpart-ui-lib is genuinely required
by the original application.

Trace its imports and consumers before changing it.

============================================================
TASK 3. RESTORE MICROFRONTEND INITIALIZATION
============================================================

Inspect and compare:

- src/main.ts
- example_main.ts if available
- webpack.config.js
- example_webpack.config.js if available
- example_package.json if available
- qpart_old/main.js
- All original source maps

Determine the exact application startup mechanism.

The original module runs inside Q.Palette 7.4.6.

The required proxy configuration is:

/api/qpartui/qpart/main.js
->
http://localhost:4200/main.js

The original route is:

/interface/qpartui/qpart-1/participant-list?page=0&size=10

The current implementation uses /participants.

Investigate and restore the original route registration
and host integration mechanism.

Inspect:

- Angular Elements
- createCustomElement
- customElements.define
- ngDoBootstrap
- bootstrapModule
- bootstrapApplication
- Host-specific registration functions
- @diasoft libraries
- Event-based initialization
- Dynamic module loading
- Webpack runtime
- Application mounting
- Host readiness notifications

Use evidence from the original implementation.

Do not assume that changing the builder alone restores
microfrontend integration.

Verify that the actual served main.js executes its entry
point independently inside the host environment.

============================================================
TASK 4. INVESTIGATE THE EMPTY PARTICIPANTS PAGE
============================================================

Currently localhost:4200/participants displays only:

"Участники"

The rest of the screen is empty.

Inspect the actual component responsible for this route.

Trace the execution chain:

Router
-> Component
-> Template
-> Child components
-> Services
-> HTTP requests
-> Response mapping
-> Table rendering

Find the exact reason why the participant table
is not displayed.

Search for:

- Empty templates
- Placeholder templates
- Empty component methods
- Missing child component registration
- Missing Angular imports
- Missing service implementations
- Missing lifecycle hooks
- Missing subscriptions
- Hardcoded empty arrays
- Conditional rendering that never becomes true
- Missing host initialization
- Missing configuration
- Silently swallowed exceptions
- Missing corporate UI dependencies

Recover the original participant-list component from
qpart_old, including its numbered JavaScript chunks
and source maps.

Pay particular attention to original file 6116.js,
which was previously identified as containing participant
list functionality.

Verify this identification through code analysis.

Restore the complete original participant list,
filters, table, pagination, sorting, actions, dialogs,
permissions and backend interactions.

A page containing only a heading is a failed result.

============================================================
TASK 5. VERIFY THE RESULT WITH ACTUAL EXECUTION
============================================================

Execute the application.

Verify the generated production files.

Verify the actual development server response.

Verify that all original widget configurations compile.

Compare the directory structure of the generated deployment
artifacts with qpart_old.

Provide a recursive comparison including:

- Missing files
- Missing widget directories
- Missing assets
- Missing entry points
- Missing runtime dependencies
- Missing configurations

Different generated chunk identifiers are acceptable
when their functionality and loading paths are correct.

Verify that the participant-list component is actually
rendered and its initialization code is executed.

Use browser automation if available.

If the corporate host is inaccessible, provide precise
diagnostic logging and verification instructions.

============================================================
STRICT REQUIREMENTS
============================================================

Do not simplify the original functionality.

Do not generate placeholder implementations.

Do not generate mock records.

Do not implement electronic applications.

Do not invent business functionality.

Do not introduce an alternative application architecture
without verified technical necessity.

Do not stop after modifying configuration files.

Do not stop after successful compilation.

Do not claim that the original application has been
restored without verifying its behavior.

Do not modify qpart_old or example files.

Continue implementation until all technically achievable
requirements are fulfilled.

At the end provide:

1. Exact differences between example_angular.json
   and the resulting angular.json.

2. Technical justification for every remaining difference.

3. List of recovered original widgets.

4. List of successfully compiled widgets.

5. Exact reason for the infinite loading spinner.

6. Exact reason for the empty Participants page.

7. List of functionality still missing.

8. Exact build and startup commands.

Start immediately. Perform actual implementation.
















I have provided a working reference Angular configuration
from another production microfrontend that successfully
operates inside the same Q.Palette application container.

The reference file is named example_angular.json.

Find it recursively inside the current project directory.

The current project is qpartui.

Your task is to adapt the existing angular.json of qpartui
using example_angular.json as the reference architecture.

Do not modify example_angular.json.
Do not modify qpart_old.

The reference project has a different business domain,
but uses the same corporate microfrontend infrastructure,
build mechanism and deployment architecture.

============================================================
1. ANALYZE THE REFERENCE PROJECT
============================================================

Read the complete contents of:

- example_angular.json
- angular.json
- package.json
- tsconfig.json
- tsconfig.app.json
- src/main.ts
- webpack.config.js, if present

Also search for optional reference files:

- example_webpack.config.js
- example_package.json

Compare the configurations field by field.

Identify all differences affecting:

- Angular compilation
- Webpack runtime
- Bundle generation
- Application bootstrap
- Microfrontend integration
- Dynamic imports
- Widget compilation
- Static assets
- Styles
- Development server
- Production build

Use the working reference project as the primary source
for infrastructure and build configuration decisions.

============================================================
2. ADAPT THE CURRENT ANGULAR.JSON
============================================================

Modify the actual angular.json in the current project.

Preserve the current project identity:

Project name: qpartui
Source root: src
Main entry point: src/main.ts
Output directory: dist/qpartui

Preserve the existing qpart-ui-lib library configuration
and other required project-specific configurations.

Adapt the reference project's build configuration,
including:

"builder": "ngx-build-plus:browser"

And the development server:

"builder": "ngx-build-plus:dev-server"

Adapt the following options from the working project
where supported by the installed versions:

"singleBundle": true,
"keepStyles": true,
"bundleStyles": true,
"commonChunk": false,
"optimization": false,
"preserveSymlinks": true,
"extraWebpackConfig": "webpack.config.js"

Restore the appropriate stylePreprocessorOptions,
production configuration, development configuration,
asset configuration and build optimization settings.

Production output must use:

"outputHashing": "none"

The main entry file must have the predictable name main.js.

Ensure all buildTarget references point to qpartui.

For example:

"buildTarget": "qpartui:build:production"

"buildTarget": "qpartui:build:development"

Correct any invalid project references, including
undefined:build references if present in the example.

Do not copy the reference project's business-specific
names, paths, identifiers or unrelated configuration.

============================================================
3. DEPENDENCY COMPATIBILITY
============================================================

Inspect the installed versions of:

- Angular
- Angular CLI
- @angular-devkit/build-angular
- TypeScript
- Webpack
- ngx-build-plus
- zone.js
- rxjs

Install a compatible version of ngx-build-plus if missing.

Use the existing npm registry and .npmrc configuration.

Respect the corporate Nexus repository configuration.

Do not change the npm registry to a public registry.

Do not blindly install the latest dependency versions.

Do not perform an unnecessary Angular upgrade or downgrade.

Do not use --force or --legacy-peer-deps to conceal
dependency incompatibilities.

Verify the actual installed builder schemas and supported
configuration properties.

Update package.json and package-lock.json consistently.

============================================================
4. WEBPACK CONFIGURATION
============================================================

If example_webpack.config.js exists, inspect it and adapt
its infrastructure configuration for qpartui.

If it does not exist, inspect the original compiled
qpart_old/main.js and determine the required Webpack
configuration.

Create or update webpack.config.js as necessary.

Ensure that the generated main.js contains its own
required Webpack runtime and can start when dynamically
loaded by Q.Palette.

Investigate the following configuration:

optimization.runtimeChunk = false
optimization.splitChunks = false

Apply these settings when required by the actual builder
behavior.

Preserve dynamic imports and correctly resolve lazy chunks.

Avoid Webpack namespace collisions with the parent
application and other microfrontends.

Verify that the custom Webpack configuration is applied
during both ng build and ng serve.

Do not manually modify generated JavaScript files.

============================================================
5. RESTORE WIDGET BUILD CONFIGURATIONS
============================================================

The reference angular.json contains individual build
configurations for independent widgets.

The current qpartui project must follow the same principle
for the original QPART widgets.

Recursively inspect qpart_old/widgets/.

Discover the actual original widget names.

Known examples include:

- participant-custom-lookup
- participant-list-lookup
- participant-lookup
- participant-payment-detail-lookup
- participant-view-widget
- participant-widget
- participant-widget-with-save

For every independently compiled QPART widget, restore
the corresponding build configuration following the
reference project's pattern.

Example:

"participant-widget": {
    "assets": [],
    "main": "src/app/widgets/participant-widget/main.ts",
    "tsConfig": "src/app/widgets/participant-widget/tsconfig.app.json",
    "outputPath": "dist/widgets/participant-widget"
}

Adapt paths according to the actual project structure
and original deployment requirements.

Recover missing widget entry points and TypeScript
configurations from available original source maps
and compiled artifacts.

Do not create empty widget implementations.

Do not copy unrelated widgets from the reference project.

Do not replace independent widgets with ordinary Angular
components merely to make compilation succeed.

============================================================
6. ASSETS AND CORPORATE LIBRARIES
============================================================

The reference project uses corporate Diasoft dependencies
and copies their assets during compilation.

Inspect qpart_old/assets/ and determine which corporate
library assets are actually required by QPART.

Investigate installed @diasoft dependencies.

Restore the required asset mappings using the same
mechanism as example_angular.json.

Preserve original relative resource paths.

Where original static assets already exist in qpart_old,
reuse them when appropriate.

Do not invent library dependencies or asset directories.

Do not blindly copy dependencies belonging exclusively
to the reference project's business functionality.

============================================================
7. Q.PALETTE INTEGRATION REQUIREMENT
============================================================

The existing Q.Palette application uses the following
proxy configuration:

Original resource:

/api/qpartui/qpart/main.js

Local replacement:

http://localhost:4200/main.js

Currently, the generated main.js begins with:

(self["webpackChunkqpartui"] =
 self["webpackChunkqpartui"] || []).push([[792], {

Browser diagnostics:

window.webpackChunkqpartui?.push === Array.prototype.push
Result: true

window.webpackChunkqpartui?.length
Result: 1

The local JavaScript chunk is downloaded successfully,
but its runtime handler is missing in the host context.

The application remains stuck on an infinite loading
spinner.

Fix this build and initialization problem.

The local development environment must support testing
through the existing Q.Palette main.js proxy.

The production build must produce artifacts suitable
for replacing the QPART files inside an existing
Q.Palette container.

Preserve the original directory structure and public
resource paths required by that container.

============================================================
8. BUILD AND VERIFY
============================================================

After implementing the configuration changes:

1. Validate angular.json against the installed schemas.
2. Install required compatible dependencies.
3. Build the qpartui application in development mode.
4. Build the qpartui application in production mode.
5. Verify the generated output directories.
6. Verify that main.js exists without filename hashing.
7. Verify that main.js includes the required runtime.
8. Verify that required dependencies are available.
9. Verify all restored widget build configurations.
10. Start the development server on port 4200.
11. Inspect the actual served http://localhost:4200/main.js.
12. Compare its initialization mechanism with qpart_old/main.js.

Verify production and development bundles independently.

Add appropriate npm scripts for:

- Local development
- Production build
- Individual widget builds
- Complete build including all recovered widgets

Ensure the complete build produces the directory structure
required for deployment into the existing Q.Palette container.

============================================================
9. IMPORTANT RESTRICTIONS
============================================================

Do not rewrite the entire application.

Do not generate another Angular project.

Do not introduce electronic applications functionality.

Do not generate mock data.

Do not replace existing business logic with simplified CRUD.

Do not copy the reference project's business functionality.

Do not modify the original reference files.

Do not delete existing source code without establishing
that it is unnecessary.

Do not hide compilation errors by disabling strict checks.

Do not stop after analyzing the differences.

Actually modify the project files, execute the build,
diagnose errors and fix them.

If full Q.Palette integration cannot be tested locally,
clearly report which integration checks remain unverified.

============================================================
10. FINAL REPORT
============================================================

Provide:

- Complete list of modified files
- Configuration differences before and after
- Installed dependency versions
- Explanation of the original runtime problem
- Exact commands for local development
- Exact commands for production build
- Exact commands for building all widgets
- Generated deployment directory structure
- Remaining integration issues

The working example_angular.json is the architectural
reference for this task.

Start by locating and reading example_angular.json,
then implement the necessary changes in the current
qpartui project.

Proceed without requesting confirmation between steps.













You are a senior Angular architect, frontend reverse engineering
specialist and Webpack integration engineer.

You are responsible for recovering an existing enterprise
Angular module from its compiled production artifacts.

The previous reconstruction is incorrect and incomplete.
It contains fabricated functionality, unrelated business
features, simplified implementations and an incorrect
application startup mechanism.

Treat the existing reconstructed source code as untrusted.
Treat qpart_old as the authoritative reference.

============================================================
1. EXACT OBJECTIVE
============================================================

Recover the COMPLETE functional implementation of the
original "Участники" (Participants) module of QPART.

This is the ONLY business module I need.

I do not need:

- Electronic applications (Электронные заявки)
- Application processing
- Insurance applications
- Application statistics
- Application dashboards
- Demo applications
- Sample business records
- Additional navigation menus
- Unrelated CRM functionality
- A newly designed standalone application

The existing implementation displaying seven electronic
applications is incorrect.

Exclude unrelated functionality from the active application
and its build wherever it is not required by Participants.

Preserve shared components, libraries and services required
by the original Participants functionality.

The scope includes EVERY feature reachable from the original
Participants module, including nested screens, dialogs,
forms, operations and dependencies.

Do not reduce this scope to basic CRUD.

============================================================
2. CRITICAL RUNTIME INTEGRATION REQUIREMENT
============================================================

QPART operates inside an existing enterprise application
called Q.Palette.

The parent application already provides an application shell,
navigation and an authenticated execution environment.

The original Participants screen is available at:

/interface/qpartui/qpart-1/participant-list?page=0&size=10

The parent application provides a built-in proxy mechanism.

The following JavaScript resource is replaced:

/api/qpartui/qpart/main.js

Proxy target:

http://localhost:4200/main.js

The locally built main.js must work when loaded through
this proxy mechanism inside the existing Q.Palette shell.

This is the PRIMARY execution scenario and acceptance test.

Currently, replacing main.js causes an infinite loading
spinner and the Participants screen never appears.

Investigate and fix this problem FIRST.

A working standalone application at localhost:4200 does
not satisfy this requirement.

Do not recreate the parent application shell.

Do not introduce a separate authentication mechanism.

Do not require changes to the existing backend.

Do not require modifications to the parent application
unless a verified technical limitation makes them necessary.

============================================================
3. RECOVER THE ORIGINAL INTEGRATION CONTRACT
============================================================

Before implementing new UI components, inspect the original
main.js and determine exactly how it integrates with the host.

Investigate:

- Original JavaScript entry point
- Bootstrap mechanism
- Angular bootstrap configuration
- Application initialization
- Module registration
- Public exports
- Global window properties
- Custom events
- Custom elements
- Dynamic component registration
- Host callbacks
- Mount and unmount lifecycle
- Routing registration
- External dependency injection
- Shared Angular dependencies
- Shared services
- Runtime configuration
- Webpack runtime
- Module Federation
- Single-SPA or custom microfrontend mechanisms
- Dynamic script loading
- Application readiness notification
- Error propagation to the host

Do not assume which integration technology is used.

Determine it from actual evidence in the original artifacts.

Compare the original main.js startup sequence with the
currently generated main.js startup sequence.

Identify every missing initialization step.

Determine the exact reason why the parent application
continues displaying the loading spinner.

Inspect asynchronous initialization, unresolved promises,
missing registrations, failed imports, runtime exceptions
and missing dependencies.

Never hide the spinner manually to simulate successful
initialization.

Restore the actual initialization mechanism.

============================================================
4. SOURCE MAP EXTRACTION AND ORIGINAL SOURCE RECOVERY
============================================================

Recursively inspect the entire qpart_old directory,
including all nested widget directories.

Find every:

- main.js
- runtime.js
- polyfills.js
- numbered JavaScript chunk
- JavaScript source map
- CSS source map
- styles.css
- JSON configuration
- localization file
- index.html

Create an automated Node.js extraction script.

Parse all source maps, including sources, sourcesContent,
sourceRoot, mappings and indexed source map sections.

Extract every available original application source file
into an isolated recovery directory.

Preserve original directory structures.

Recover available:

- TypeScript sources
- Angular templates
- Component styles
- Services
- Models
- Interfaces
- Modules
- Routing
- Directives
- Pipes
- Guards
- Interceptors
- Shared libraries
- Bootstrap code

Keep conflicting source versions separately and record
which compiled artifact each source originated from.

Protect against invalid paths and directory traversal
during extraction.

If sourcesContent exists, prioritize recovered original code
over any previously generated implementation.

If source maps are missing or incomplete, analyze compiled
JavaScript through automated AST parsing, formatting,
module extraction and dependency tracing.

Use programmatic analysis to avoid wasting context on
entire minified bundles.

Do not skip files because they are large.

Do not skip functionality because it is complex.

============================================================
5. WEBPACK CHUNKS AND BUILD COMPATIBILITY
============================================================

The original application dynamically loads numbered
JavaScript files.

Observed examples include:

5144.js
117.js
6116.js

Additional numbered chunks exist in qpart_old.

Investigate the original Webpack runtime and determine:

- Chunk loading mechanism
- Chunk dependencies
- Public path
- Chunk filename generation
- Webpack runtime configuration
- Dynamic import resolution
- Chunk registration namespace
- Shared runtime requirements
- External library requirements

Remember that only main.js is currently replaced through
the host application proxy.

Determine where the locally generated main.js attempts
to load its additional JavaScript files from.

Prevent accidental mixing of the original production
chunks with incompatible newly generated chunks.

Design a compatible development build that works with
the existing main.js proxy whenever technically possible.

Consider bundling required runtime code and dependencies
into main.js when compatible with the original host contract.

If additional local chunks are required, configure their
loading correctly and provide the exact additional proxy
mappings if unavoidable.

Verify that the development server does not introduce
incompatible HMR, live reload or runtime dependencies.

Verify compatibility with the actual host script loading
mechanism, including classic scripts versus ES modules.

Do not blindly change the Angular or Webpack version.

Determine the appropriate versions from original artifacts.

============================================================
6. COMPLETE PARTICIPANTS FUNCTIONALITY
============================================================

Recover the original Participants interface with maximum
visual and behavioral fidelity.

The original screen contains the following functionality.

FILTERS:

- Вид
- Тип
- Номер
- Наименование
- ИНН
- Дата регистрации/рождения
- Место регистрации/рождения
- Состояние
- Теги
- Группа участника событий
- Search
- Reset
- Refresh
- Advanced filtering

TABLE:

- Row selection
- Participant icons
- Вид
- Тип
- Номер
- Наименование
- ИНН
- Дата регистрации/рождения
- Место регистрации/рождения
- Теги
- Состояние
- Status visualization
- Sorting
- Server-side pagination where used
- Page size selection
- Total record count
- Row actions
- Table configuration

OPERATIONS:

- Participant viewing
- Participant creation
- Participant editing
- Additional row actions
- All dropdown menu actions
- All original dialogs
- All original forms
- All original validations
- All original lookup components
- All original state transitions
- All permission-dependent actions

Investigate and restore every additional functionality
found in the original Participants implementation.

This includes, wherever present in the original:

- Participant groups
- Participant relationships
- Participant business activities
- Participant business services
- Participant types
- Addresses
- Contacts
- Documents
- Payment details
- Bank details
- Custom attributes
- Attachments
- Tags
- History
- Version comparison
- Related entities
- Dynamic forms
- State machine transitions
- Bulk operations
- Context menus
- Nested participant cards

These lists are the starting point for investigation.

The actual original implementation determines the complete
functional scope.

Do not invent missing business requirements.

Do not limit implementation to features visible in the
initial screenshot.

============================================================
7. ORIGINAL BACKEND INTEGRATION
============================================================

Recover every original backend interaction used by
the Participants module.

Previously identified services include:

- ParticipantReadsService
- QCustomFieldsService
- DictionaryService
- OptionsReadsService

Discover all other required services automatically.

Recover exact:

- URLs
- HTTP methods
- API prefixes
- Query parameters
- Request bodies
- Response structures
- DTO transformations
- Pagination parameters
- Sorting parameters
- Search parameters
- Authorization integration
- HTTP interceptors
- Error handling
- Retry behavior where present
- Request execution conditions
- RxJS subscriptions and transformations

Observed original network requests include:

- States
- Tags
- ParticipantPa...
- AvailableTran...
- participant-t...
- VersionSettin...
- participants
- ParticipantKi...

Determine their full names and contracts from the original
artifacts.

Never invent endpoints based on truncated names.

NEVER introduce:

- Hardcoded business records
- Fake participant lists
- Mock production services
- Fake statistics
- Randomly generated business data
- Artificial successful responses
- Empty placeholder implementations
- Silent exception swallowing
- Fake loading delays

All production functionality must use the original backend
contracts and actual application data.

============================================================
8. WIDGETS AND ASSETS
============================================================

Restore every original widget required directly or indirectly
by the Participants module.

Original widget directories include:

- participant-custom-lookup
- participant-list-lookup
- participant-lookup
- participant-payment-detail-lookup
- participant-view-widget
- participant-widget
- participant-widget-with-save

Inspect each widget's original entry point, source maps,
dependencies, public interface and integration mechanism.

Determine which widgets are independent applications and
which are internal Angular components.

Recover their original:

- Inputs
- Outputs
- Events
- Data binding
- Validation
- Backend interaction
- Host communication
- Lifecycle
- Visual appearance

Compare qpart_old/assets against current project assets
recursively using relative paths and file hashes.

Restore required original assets without redesigning them.

Include original:

- Form configurations
- Search-box configurations
- Russian translations
- Dictionary configurations
- CSS
- Images
- Icons
- Fonts
- Themes
- Shared UI resources

Pay special attention to assets/search-box/**/main.json.

Determine how these configuration files are interpreted
and used by the original application.

Do not replace configuration-driven functionality with
invented Angular components.

============================================================
9. VISUAL FIDELITY
============================================================

The original Participants interface is the visual reference.

Recover original templates, styles, component libraries
and layout.

Preserve:

- Table density
- Component dimensions
- Typography
- Colors
- Spacing
- Icons
- Column order
- Filter placement
- Buttons
- Dropdowns
- Status badges
- Pagination
- Dialogs
- Form layouts
- Responsive behavior

Do not redesign the application.

Do not create a modern alternative UI.

Do not substitute original corporate UI components with
simplified generic components when the original implementation
can be recovered.

Identify styles and dependencies supplied by the host.

============================================================
10. EXECUTION STRATEGY
============================================================

Work in the following order:

1. Inventory original artifacts and extract source maps.
2. Recover the original host integration contract.
3. Fix the infinite loading spinner.
4. Restore the participant-list route.
5. Restore original services and backend requests.
6. Restore the complete participant table.
7. Restore filters, sorting and pagination.
8. Restore participant viewing.
9. Restore participant creation and editing.
10. Restore all nested forms and widgets.
11. Restore all remaining original participant operations.
12. Restore visual fidelity.
13. Verify the complete integration.

Continue working through all phases automatically.

Do not finish after completing a single phase.

Do not stop after creating a plan or documentation.

Do not ask for confirmation between phases.

Preserve unrelated user modifications.

Keep qpart_old unchanged.

Use small, verifiable implementation steps.

============================================================
11. PREVENT INCOMPLETE IMPLEMENTATIONS
============================================================

Create and maintain RECOVERY_STATUS.md.

For every original feature record:

- Feature name
- Original source or compiled artifact
- Original component or method
- Required dependencies
- Reconstructed source file
- Implementation status
- Verification status
- Remaining differences
- Blocking dependencies

Use the following statuses:

NOT_STARTED
IN_PROGRESS
PARTIALLY_IMPLEMENTED
IMPLEMENTED_UNVERIFIED
VERIFIED
BLOCKED

Never mark a feature VERIFIED without actual verification.

Never mark a simplified implementation as complete.

Never mark the entire task complete while required features
are missing.

If context becomes limited, save detailed progress,
remaining work and the next exact implementation step
in RECOVERY_STATUS.md.

Resume from that file after context compaction.

Complexity, source file size and context consumption are
not reasons to intentionally discard functionality.

============================================================
12. ACCEPTANCE CRITERIA
============================================================

The project must produce maintainable, editable Angular
source code.

The recovered application must build successfully.

The generated main.js must support integration with
the existing Q.Palette proxy mechanism.

The original Participants route must initialize correctly.

The infinite loading spinner must be resolved through
the correct initialization mechanism.

The Participants interface must display actual backend data.

All original participant functionality must be recovered
to the extent supported by available artifacts.

All reachable participant operations must be accounted for.

The resulting application must preserve original business
logic and visual behavior.

The active application must contain no unrelated electronic
application dashboard or fabricated business data.

Do not use the original compiled main.js as a permanent
replacement for recovered editable source code.

Build success is only one acceptance criterion.

If access to the actual Q.Palette environment is unavailable,
clearly distinguish locally verified behavior from integration
behavior that remains unverified.

For operations modifying real backend data, use an authorized
test environment and test records.

If external dependencies or missing artifacts prevent
completion, identify the exact missing dependency, affected
functionality and required corrective action.

Continue implementing all independent functionality.

START NOW.

First analyze the original main.js integration contract,
source maps and chunk loading mechanism.

Then implement the complete Participants module.

Do not produce another simplified demonstration application.








The previous reconstruction is fundamentally incomplete.

Your own report confirms that you replaced complex original
business logic with simplified CRUD implementations.

The reconstructed application has substantially different UI,
routing, data loading, architecture and functionality.

Your task is to recover the ORIGINAL application from qpart_old
with maximum achievable fidelity.

Do not generate an alternative application based on your
assumptions about its business domain.

IMPORTANT RULES:

- Do not invent business logic.
- Do not invent UI components.
- Do not invent API endpoints.
- Do not generate mock data.
- Do not hardcode business records.
- Do not replace complex functionality with simplified CRUD.
- Do not simplify the original architecture.
- Do not consider successful compilation proof of restoration.
- Do not modify qpart_old.
- Preserve existing user changes.
- Do not stop after analysis. Implement confirmed corrections.

PHASE 1. SOURCE MAP RECOVERY — HIGHEST PRIORITY

Recursively scan the entire qpart_old directory.

Find ALL:
- *.js
- *.js.map
- *.css
- *.css.map
- *.json
- index.html
- numbered JavaScript chunks
- nested widget applications

Write a Node.js script that parses EVERY source map.

Inspect:
- sources
- sourcesContent
- sourceRoot
- names
- mappings
- sections, if present

Extract every available original source file from
sourcesContent into a separate recovery directory.

Preserve original directory structure and filenames wherever
possible.

Recover:
- TypeScript
- HTML templates
- SCSS/CSS
- Angular modules
- Components
- Services
- Interfaces
- Models
- Pipes
- Directives
- Guards
- Interceptors
- Routing configuration
- Environment configuration
- Application bootstrap
- Shared libraries

Separate application sources from third-party dependencies.

Handle duplicate paths safely. Keep conflicting versions
separately and record their originating bundle.

Do not allow source map paths to write outside the recovery
directory.

Do not overwrite existing project sources during extraction.

Report exact numbers:
- Source maps discovered
- Source maps parsed
- Source maps containing sourcesContent
- Original application source files recovered
- Third-party source files discovered
- Missing source contents
- Conflicting source files

Use automated extraction instead of manually reading entire
minified bundles through the LLM context.

PHASE 2. ORIGINAL ARCHITECTURE RECOVERY

Determine the actual original architecture by inspecting
recovered sources and compiled artifacts.

Investigate:
- Angular version
- PrimeNG version
- Webpack configuration and runtime
- Application entry points
- Angular bootstrap mechanism
- Lazy-loaded modules
- Dynamic imports
- Shared dependencies
- Custom Angular libraries
- Angular Elements
- Module Federation
- Microfrontend integration
- External application shell integration
- Widget registration
- Runtime configuration
- External dependency injection

Investigate whether QPART runs inside an external Q.Palette
application shell.

Determine which functionality belongs to the external shell
and which functionality belongs to QPART.

Do not assume any architecture without evidence.

PHASE 3. ROUTING AND ENTRY POINTS

The original application was observed at:

/interface/qpartui/qpart-1/participant-list?page=0&size=10

The reconstructed application currently opens:

http://localhost:4200/digital-apps

Determine why.

Inspect all routing and bootstrap files, including:

src/main.ts
src/app/app.ts
src/app/app.component.ts
src/app/app-module.ts
src/app/app-routing-module.ts
src/app/app-routing.module.ts
angular.json
index.html

There are potentially duplicate or competing routing and
bootstrap implementations.

Determine which files are actually used at runtime.

Recover the original routes, redirects, route parameters,
query parameters and navigation behavior.

Separate external shell routing from internal application
routing.

Restore the participant-list screen as the first fully
verified functional scenario.

PHASE 4. REMOVE FABRICATED IMPLEMENTATIONS

Audit every existing implementation inside:

src/app/features/
src/app/widgets/
src/app/core/
src/app/shared/
src/assets/
public/

Search for:
- Hardcoded business records
- Fake application lists
- Mock services
- Artificial statistics
- Static arrays representing backend responses
- Placeholder components
- Empty methods
- TODO implementations
- Simplified CRUD implementations
- Observable.of() returning fabricated data
- setTimeout simulating backend calls
- Fake success responses
- Invented API endpoints
- Components without corresponding original functionality

Specifically investigate the origin of the electronic
applications dashboard displaying 7 applications and records
such as ЭЗ-2024-001.

For every implementation determine whether it is supported
by evidence from qpart_old.

Classify it as:

1. Original recovered source.
2. Verified reconstruction.
3. Partially reconstructed.
4. Fabricated implementation.
5. External dependency.
6. Unverified implementation.

Replace fabricated implementations with recovered original
sources wherever possible.

Do not delete entire directories based on their names.
Check routing, imports, dynamic registrations, configuration
references and external consumers first.

PHASE 5. WIDGET ARCHITECTURE

The original application contains directories such as:

widgets/participant-custom-lookup/
widgets/participant-list-lookup/
widgets/participant-lookup/
widgets/participant-payment-detail-lookup/
widgets/participant-view-widget/
widgets/participant-widget/
widgets/participant-widget-with-save/

Discover all additional widgets automatically.

These directories contain their own compiled artifacts,
including main.js, index.html, polyfills.js, styles.css,
numbered JavaScript chunks and source maps.

Determine whether these are independent Angular applications,
custom elements, dynamically loaded applications or another
integration mechanism.

Recover each widget from its own source maps and bundles.

Determine its:
- Entry point
- Bootstrap
- Public URL
- Inputs
- Outputs
- Events
- Dependencies
- API calls
- Communication with the host application
- Build configuration

Compare the original architecture with the current
src/app/widgets and src/app/features directories.

Determine which existing components belong to features,
which belong to widgets and which were invented.

Restore the original responsibilities and build structure.

Do not blindly move features into widgets.

PHASE 6. RESTORE PARTICIPANT LIST

Recover the complete original participant-list implementation.

The original screen contains:

- Вид
- Тип
- Номер
- Наименование
- ИНН
- Дата регистрации/рождения
- Место регистрации/рождения
- Теги
- Состояние
- Группа участника событий
- Sorting
- Pagination
- Advanced filtering
- Row actions
- Status indicators
- Participant creation
- Participant editing
- Participant viewing

Recover the complete implementation from original sources
and bundles.

Investigate all original services, including:

ParticipantReadsService
QCustomFieldsService
DictionaryService
OptionsReadsService

Find every additional service and dependency used by the
original participant-list component.

Restore:
- Actual HTTP requests
- Request parameters
- Response mapping
- Pagination
- Sorting
- Filtering
- Permissions
- State transitions
- Dynamic attributes
- Related entities
- Error handling
- Loading indicators
- Navigation
- Table actions

The original Network tab shows requests including:

States
Tags
ParticipantPa...
AvailableTran...
VersionSettin...
participants

Recover their exact URLs, methods, parameters and execution
conditions from the original code.

Do not guess truncated endpoint names.

PHASE 7. RESTORE ASSETS AND VISUAL DESIGN

Recursively compare qpart_old/assets with the reconstructed
assets.

Compare file paths, file contents and checksums.

Restore original static assets wherever applicable.

Investigate:
- assets/search-box/**/main.json
- form-settings
- locale
- qpartui
- qdaui
- qdaui-ui-lib
- Other original asset directories
- Translation files
- Fonts
- Icons
- Global styles
- PrimeNG themes
- Original component styles
- CSS variables
- External shell styles

Recover the actual mechanism responsible for loading these
resources.

Restore the original visual appearance as closely as possible.

Do not introduce a new visual design.

PHASE 8. BUILD AND VERIFICATION

Build the recovered project.

Verify both the development server and production output.

If browser automation is available, verify:
- Application bootstrap
- Participant list navigation
- Actual HTTP requests
- Data rendering
- Filtering
- Sorting
- Pagination
- Participant details
- Widget initialization
- Browser console errors
- Missing resources
- Failed chunk loading

If the backend is inaccessible, continue recovering the
original frontend implementation and explicitly identify
unverified runtime behavior.

Do not replace unavailable backend functionality with mocks
inside production code.

COMPLETION CRITERIA

The primary objective is functional and architectural
equivalence with qpart_old.

Successful compilation alone is insufficient.

Maintain RECOVERY_STATUS.md containing:

- Original component or feature
- Original source or bundle reference
- Recovered source file
- Recovery status
- Missing functionality
- Verification status

Update this file after every phase so that recovery can
continue even after context window exhaustion.

Do not mark partially reconstructed features as completed.

Start immediately with automated extraction of ALL source
maps from qpart_old.

Use the recovered original source code as the authoritative
reference for all subsequent work.










Исправь восстановленный Angular-проект QPART. В рабочем каталоге есть предыдущая реконструкция и каталог qpart_old с артефактами оригинальной сборки. Найди фактические пути. Оригинал используй для сравнения, изменения вноси в восстановленный проект.

Цель — получить редактируемые исходники, из которых собирается приложение, совместимое с оригиналом по поведению, публичным путям, подключению виджетов и запросам к backend. В текущей реконструкции есть подозрение, что часть виджетов и assets была создана по догадке. Проверь это по файлам и исправь подтверждённые расхождения. Выполни работу в репозитории до сборки и проверки результата.

Что известно по фотографиям

- В оригинале есть widgets/participant-custom-lookup/, participant-list-lookup/, participant-lookup/, participant-payment-detail-lookup/, participant-view-widget/, participant-widget/ и participant-widget-with-save/. Проверь полный список на диске.
- В оригинальном widgets/participant-custom-lookup/ видны index.html, main.js и main.js.map, polyfills.js и его карта, styles.css, а также 117.js, 746.js, 822.js и соответствующие .map. Числовые JS встречаются и за пределами этого каталога. Учитывай полный путь каждого файла: два файла с именем 117.js могут принадлежать разным сборкам.
- В оригинале есть assets/search-box/country/main.json, а рядом — каталоги currency, territory, object-type, appeal-objects, appeal-subjects и другие. В реконструкции есть src/app/widgets/search-box/ с currency-widget.component.ts, object-type-widget.component.ts, territory-widget.component.ts и другими компонентами. Сходство названий само по себе не доказывает, что эти компоненты воспроизводят работу оригинальных JSON.
- В новом проекте на фото виден src/assets/qpartui/i18n/en.json. В Network старого при работе экрана видны два запроса с именем ru.json, один из ответов содержит calendar.firstDayOfWeek, dayNames и monthNames. Полные URL на фото не видны. Установи их по загрузчику и файлам оригинала.
- На экране со списком участников в Network оригинала видны 5144.js, 117.js, 6116.js и запросы с именами States?page…, Tags, ParticipantPa…, AvailableTran…, VersionSettin… и participants?…. У Tags на снимке видна ошибка. В показанном фрагменте Network реконструкции видны main.js, локализации, стили и шрифты. Используй эти наблюдения как ориентиры. Полные endpoint, параметры и причины ошибок выясни по коду или воспроизведению.

Порядок работы

1. Разбери оригинал по точкам входа. Найди все index.html, основные bundles, числовые чанки и source maps основного приложения и каждого виджета. Начни с проверки sources и sourcesContent в .map. Если карта содержит исходные TS, HTML или стили приложения, используй их для восстановления. Учитывай принадлежность карты конкретному bundle и отделяй код приложения от Angular и сторонних библиотек. Если исходного текста в карте нет, восстанавливай нужную логику по bundle и его чанкам.

2. Возьми один сквозной сценарий — открытие списка участников. Проследи его в оригинале от маршрута или команды меню до появления строк таблицы. Установи, какая точка входа активируется, какой компонент создаётся, откуда берутся настройки, что запускает первый запрос participants, как формируются параметры и как ответ попадает в таблицу. Затем пройди ту же цепочку в новом проекте, найди первое расхождение и исправь его. Если в новом проекте запрос вообще не отправляется, сначала выясни, до какого шага доходит выполнение.

3. Восстанови способ подключения виджетов. На примере participant-custom-lookup установи, кто его загружает, по какому URL, какой файл служит точкой входа, как определяются пути к соседним чанкам и как виджет получает входные данные и возвращает результат. Механизм интеграции определи по оригиналу. Затем проверь остальные widgets/* по той же методике. Если внешняя система обращается к фиксированному пути, обычная сборка нового проекта должна публиковать рабочий виджет по этому пути вместе с его зависимостями. Простое копирование старого main.js в dist не завершает восстановление редактируемого виджета.

4. Сверь assets по относительному пути и содержимому. Для статических ресурсов оригинала используй исходные файлы. Для assets/search-box начни с country/main.json: прочитай его, найди код, который загружает эту конфигурацию, и проследи, как на её основе работает поиск. Проверь остальные конфигурации и фактическую роль компонентов из src/app/widgets/search-box/. Аналогично проверь локализации, настройки форм и меню. Убедись, что итоговый build публикует ресурсы там, где их запрашивает приложение. Для JSON проверь также содержимое ответа: dev-сервер может вернуть index.html с HTTP 200 по отсутствующему пути.

5. Проверь реконструированный код на заглушки и придуманные реализации. Приоритет — компоненты, которые участвуют в проверяемых сценариях: пустые обработчики, статические массивы вместо загрузки данных, фиктивные ответы, потерянные подписки и регистрации виджетов. Сопоставь каждый подозрительный фрагмент с картой исходников, оригинальным bundle, конфигурацией или наблюдаемым поведением. Сохрани пользовательские правки. Удаляй компонент только после проверки его использования, включая регистрацию по строковому имени и ссылки из JSON.

6. Собери проект и проверь результат через штатную точку входа. Если доступен браузер, открой список участников, проверь запрос и отображение строк, затем открой один реально подключённый lookup и выполни выбор участника. Проверь Network и Console. Сравнивай полные URL, метод, статус, тип и содержимое ответа. У файлов main.js в Network могут быть разные URL. Имена внутренних чанков после пересборки могут отличаться; проверяй, что нужный код действительно загружается и выполняется. Если браузер, авторизация или backend недоступны, выполни независимые проверки и точно укажи границу проверенного.

В конце дай короткий отчёт:
- где именно расходились оригинал и реконструкция;
- какие файлы ты исправил и на какой оригинальный файл или source map опирался;
- какой командой собрал проект и какие сценарии фактически прошёл;
- что осталось непроверенным и какой конкретный материал нужен для проверки.

Начни с qpart_old, source maps и сценария списка участников. После диагностики сразу вноси исправления. Если информации не хватает только для одного участка, продолжай работу по остальным.



$map = Get-Content '.\qpart\widgets\participant-view-widget\main.js.map' -Raw -Encoding UTF8 | ConvertFrom-Json

for ($i = 0; $i -lt $map.sources.Count; $i++) {
    $name = $map.sources[$i]
    if ($map.sourcesContent[$i] -and $name -match '\.(ts|html|scss)$' -and $name -notmatch 'node_modules') {
        "$i  $name"
    }
}


SELECT string_agg(
    format(
        $sql$
        SELECT t.ctid::text AS row_location,
               t.changedate::text AS changedate,
               %L AS column_name,
               t.%I::text AS bad_value
        FROM qapcagentnpf.qagr_agreement t
        WHERE t.changedate > '2026-12-04T12:10:47.397000'
          AND t.%I NOT BETWEEN DATE '0001-01-01' AND DATE '9999-12-31'
        $sql$,
        column_name, column_name, column_name
    ),
    E'\nUNION ALL\n' ORDER BY ordinal_position
) AS diagnostic_sql
FROM information_schema.columns
WHERE table_schema = 'qapcagentnpf'
  AND table_name = 'qagr_agreement'
  AND data_type = 'date';



BEGIN;

UPDATE qcppstatementforpayment.qcpp_pensionreestrcontents
SET extendedattributesjson = replace(
    extendedattributesjson,
    repeat(' ', 2) || 'ПАО СБЕРБАНК',
    ' ПАО СБЕРБАНК'
)
WHERE statementforpaymentid = 4378
  AND extendedattributesjson LIKE '%' || repeat(' ', 2) || 'ПАО СБЕРБАНК%';




UPDATE target_table t
SET
    firstname  = el.firstname,
    middlename = el.middlename,
    lastname   = el.lastname,
    fullname   = el.fullname,
    positionid = e.positionid,
    positionname = p.name
FROM mdpemp_employeelng el
JOIN mdpemp_employee e
    ON e.employeeid = el.employeeid
LEFT JOIN mdpemp_positionlng p
    ON p.positionid = e.positionid
    AND p.locale = 'ru'
WHERE t.employeeid = el.employeeid
  AND el.locale = 'ru';





{
  "$schema": "https://vega.github.io/schema/vega/v5.json",
  "title": "Просроченные заявки TESSA",
  "width": 730,
  "autosize": "none",
  "signals": [
    {
      "name": "height",
      "update": "max(80, 40 + length(data('rows')) * 21)"
    }
  ],
  "data": [
    {
      "name": "logs",
      "url": {
        "index": "pds-dslog-*",
        "body": {
          "size": 0,
          "query": {
            "bool": {
              "filter": [
                {
                  "range": {
                    "@timestamp": {
                      "lte": "now"
                    }
                  }
                }
              ],
              "minimum_should_match": 1,
              "should": [
                {
                  "bool": {
                    "filter": [
                      {
                        "range": {
                          "@timestamp": {
                            "%timefilter%": true
                          }
                        }
                      },
                      {
                        "match_phrase": {
                          "service": "qppnpftessaexchangemessage"
                        }
                      },
                      {
                        "match_phrase": {
                          "message": "Message received from TESSA"
                        }
                      },
                      {
                        "match_phrase": {
                          "message": "paymentsAssignment = UniversalApplicationsDTO"
                        }
                      }
                    ]
                  }
                },
                {
                  "bool": {
                    "filter": [
                      {
                        "range": {
                          "@timestamp": {
                            "gte": {
                              "%timefilter%": "min"
                            },
                            "lte": {
                              "%timefilter%": "max",
                              "shift": -15,
                              "unit": "minute"
                            }
                          }
                        }
                      },
                      {
                        "match_phrase": {
                          "service": "qppnpfpensionappassignpayments"
                        }
                      },
                      {
                        "match_phrase": {
                          "message": "Сообщение успешно обработано и отправлено"
                        }
                      }
                    ]
                  }
                }
              ]
            }
          },
          "aggs": {
            "tessa_events": {
              "scripted_metric": {
                "init_script": "state.events = new ArrayList();",
                "map_script": {
                  "lang": "painless",
                  "source": "def src = params['_source'];\nif (src == null || src.message == null || doc['@timestamp'].size() == 0) return;\nboolean received = 'qppnpftessaexchangemessage'.equals(src.service);\nString message = src.message;\nString marker = received ? 'ID_Tessa' : 'Tessa_ID';\nint at = message.indexOf(marker);\nif (at < 0) return;\nString tail = message.substring(at + marker.length()).trim();\nif (!tail.startsWith('=')) return;\ntail = tail.substring(1).trim();\nif (!tail.startsWith(\"'\")) return;\nint end = tail.indexOf(\"'\", 1);\nif (end != 37) return;\nString uuid = tail.substring(1, end).toLowerCase();\nlong timestamp = doc['@timestamp'].value.toInstant().toEpochMilli();\nstate.events.add(['uuid': uuid, 'time': timestamp, 'received': received]);"
                },
                "combine_script": "return state.events;",
                "reduce_script": "def successByUuid = new HashMap();\ndef arrivals = new ArrayList();\n\nfor (def shard : states) {\n  if (shard == null) continue;\n  for (def event : shard) {\n    if (event['received'] == true) {\n      arrivals.add(event);\n    } else {\n      def uuid = event['uuid'];\n      def times = successByUuid.get(uuid);\n      if (times == null) {\n        times = new ArrayList();\n        successByUuid.put(uuid, times);\n      }\n      times.add(event['time']);\n    }\n  }\n}\n\nfor (def arrival : arrivals) {\n  long startedAt = arrival['time'];\n  long deadline = startedAt + 900000L;\n  def earliest = null;\n  def candidates = successByUuid.get(arrival['uuid']);\n  if (candidates != null) {\n    for (def candidate : candidates) {\n      long successAt = candidate;\n      if (successAt >= startedAt && successAt <= deadline &&\n          (earliest == null || successAt < earliest)) {\n        earliest = successAt;\n      }\n    }\n  }\n  arrival.put('processed', earliest);\n}\nreturn arrivals;"
              }
            }
          }
        }
      },
      "format": {
        "property": "aggregations.tessa_events.value"
      }
    },
    {
      "name": "rows",
      "source": "logs",
      "transform": [
        {
          "type": "filter",
          "expr": "test(regexp('^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$'), datum.uuid)"
        },
        {
          "type": "formula",
          "as": "priority",
          "expr": "isValid(datum.processed) ? 2 : now() >= datum.time + 900000 ? 0 : 1"
        },
        {
          "type": "formula",
          "as": "status",
          "expr": "datum.priority === 0 ? 'Просрочено' : datum.priority === 1 ? 'Ожидает' : 'Успешно'"
        },
        {
          "type": "filter",
          "expr": "datum.status === 'Просрочено'"
        },
        {
          "type": "window",
          "sort": {
            "field": [
              "priority",
              "time"
            ],
            "order": [
              "ascending",
              "descending"
            ]
          },
          "ops": [
            "row_number"
          ],
          "as": [
            "row"
          ]
        }
      ]
    }
  ],
  "marks": [
    {
      "type": "text",
      "encode": {
        "update": {
          "x": {
            "value": 5
          },
          "y": {
            "value": 16
          },
          "fontWeight": {
            "value": "bold"
          },
          "text": {
            "signal": "length(data('rows')) ? 'Статус   ·   Время получения   ·   UUID   ·   Время успеха' : 'За выбранный период нет просроченных заявок'"
          }
        }
      }
    },
    {
      "type": "text",
      "from": {
        "data": "rows"
      },
      "encode": {
        "update": {
          "x": {
            "value": 5
          },
          "y": {
            "signal": "18 + datum.row * 21"
          },
          "font": {
            "value": "monospace"
          },
          "fontSize": {
            "value": 12
          },
          "fill": {
            "signal": "datum.priority === 0 ? '#b42318' : '#475467'"
          },
          "text": {
            "signal": "pad(datum.status, 12) + timeFormat(datum.time, '%d.%m %H:%M:%S') + '   ' + datum.uuid + '   ' + (isValid(datum.processed) ? timeFormat(datum.processed, '%d.%m %H:%M:%S') : '—')"
          }
        }
      }
    }
  ]
}





package ru.pds.participant.marker.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.pds.participant.marker.dto.MarkerRequest;
import ru.pds.participant.marker.dto.MarkerResponse;
import ru.pds.participant.marker.exception.MarkerException;
import ru.pds.participant.marker.service.ParticipantInvalidPassportService;
import ru.pds.participant.marker.service.ParticipantTerroristService;

@RestController
@RequestMapping("/api/v1/participants")
@RequiredArgsConstructor
public class ParticipantMarkerController {

    private final ParticipantTerroristService terroristService;
    private final ParticipantInvalidPassportService invalidPassportService;

    /** Установка/снятие признака «Принадлежность к Перечням Росфинмониторинга». */
    @PostMapping("/markers/terrorist")
    public MarkerResponse applyTerrorist(@Valid @RequestBody MarkerRequest request, Principal principal) {
        return terroristService.apply(request, login(principal));
    }

    /** Установка/снятие признака «Недействительный паспорт». */
    @PostMapping("/markers/invalid-passport")
    public MarkerResponse applyInvalidPassport(@Valid @RequestBody MarkerRequest request, Principal principal) {
        return invalidPassportService.apply(request, login(principal));
    }

    /** Журнал признака по ФЛ — для вкладки в карточке клиента. */
    @GetMapping("/{participantId}/markers/terrorist")
    public List<MarkerResponse> terroristJournal(@PathVariable("participantId") Long participantId) {
        return terroristService.journal(participantId);
    }

    @GetMapping("/{participantId}/markers/invalid-passport")
    public List<MarkerResponse> invalidPassportJournal(@PathVariable("participantId") Long participantId) {
        return invalidPassportService.journal(participantId);
    }

    @ExceptionHandler(MarkerException.class)
    public ProblemDetail handleMarkerException(MarkerException e) {
        return ProblemDetail.forStatusAndDetail(e.getStatus(), e.getMessage());
    }

    private static String login(Principal principal) {
        return principal != null ? principal.getName() : "unknown";
    }
}
