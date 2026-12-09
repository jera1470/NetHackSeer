# NetHackSeer Testing Standards

All unit and instrumented tests in NetHackSeer follow three core standards: **AAA structure**, **unified naming**, and the **Android Test Pyramid + F.I.R.S.T. principles**.

---

## 1. AAA Structure (Arrange / Act / Assert)

Split every test body into three distinct phases separated by blank lines (or `// Arrange`, `// Act`, `// Assert` comments when helpful):

- **Arrange**: Prepare test entities, `FakeDaos`, `SavedStateHandle`, or Compose UI content.
- **Act**: Trigger the single action under test (call a method, update a query, or tap a UI node).
- **Assert**: Verify the expected state, return value, or displayed UI node.

```kotlin
// Emits Error state when entity ID is not found in any repository table
@Test
fun loadEntity_unknownId_emitsNotFoundError() = runTest {
    // Arrange
    val savedStateHandle = SavedStateHandle(mapOf("entityId" to "NonExistent"))
    val viewModel = DetailViewModel(savedStateHandle, repository)

    // Act
    val state = viewModel.uiState.first { it !is EntityUiState.Loading }

    // Assert
    assertTrue(state is EntityUiState.Error)
}
```

Keep each test focused on **one logical behavior**.

---

## 2. Naming & Comment Convention

### Test Function Names
Use `subject_condition_expectedOutcome` (three parts separated by underscores, camelCase within each part, **no numbers**):

- **Subject**: Function, ViewModel, DAO, or UI component (`loadEntity`, `searchBar`, `monsterDao`).
- **Condition**: Input, state, or user interaction (`unknownId`, `invalidQuery`, `typingExcalibur`).
- **Expected Outcome**: Observable result (`emitsNotFoundError`, `displaysNoResultsMessage`).

Examples:
- `search_emptyOrWhitespaceQuery_returnsEmptyList`
- `loadType_invalidTypeId_emitsError`
- `searchBar_clearButton_resetsQuery`

### Descriptive Comments
Place a **single-line descriptive sentence** above every `@Test` annotation (no numbered prefixes like `// 1.`):

```kotlin
// Restores complete entity list when search query is cleared
@Test
fun onSearchQueryChange_emptyQuery_restoresAllEntities() = runTest { ... }
```

---

## 3. Android Test Pyramid & F.I.R.S.T.

### Test Tiers & Package Layout
Place tests by scope and domain package:

| Tier                  | Target % | Location                        | Tools & Fakes                                                               |
|:----------------------|:---------|:--------------------------------|:----------------------------------------------------------------------------|
| **JVM Unit Tests**    | ~70%     | `app/src/test/.../`             | `FakeDaos`, `TestEntityFactory`, `MainDispatcherRule`, `runTest`            |
| **DAO / Integration** | ~20%     | `app/src/androidTest/.../data/` | `Room.inMemoryDatabaseBuilder`, `DatabasePopulationTest`                    |
| **Compose UI / E2E**  | ~10%     | `app/src/androidTest/.../`      | `v2.createComposeRule`, `v2.createAndroidComposeRule`, `Espresso.pressBack` |

Domain packages mirror production features: `data`, `detail`, `navigation`, `search`, `ui/typelist`, `ui/utils`, and `testutils`.

### F.I.R.S.T. Checklist
- **Fast**: Keep pure logic, formatting, repository, and ViewModel tests on the local JVM (`app/src/test`).
- **Isolated**: Create fresh `FakeDaos` or a fresh in-memory Room DB in `@Before`; never depend on another test's execution order.
- **Repeatable**: Use `MainDispatcherRule` for ViewModels and `waitForIdle()` / `waitUntil()` with `v2` Compose test rules (`StandardTestDispatcher`).
- **Self-Validating**: Use explicit `assertEquals`, `assertTrue`, `assertNotNull`, or Compose `assertIsDisplayed` checks.
- **Timely**: Add or update tests in the same PR as every feature or bug fix.
