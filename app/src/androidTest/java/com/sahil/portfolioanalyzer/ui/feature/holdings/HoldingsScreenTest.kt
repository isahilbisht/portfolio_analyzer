package com.sahil.portfolioanalyzer.ui.feature.holdings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sahil.portfolioanalyzer.domain.model.Holding
import com.sahil.portfolioanalyzer.domain.usecase.UpsertHoldingUseCase
import com.sahil.portfolioanalyzer.ui.feature.addholding.AddEditHoldingContent
import com.sahil.portfolioanalyzer.ui.feature.addholding.AddEditHoldingEvent
import com.sahil.portfolioanalyzer.ui.feature.addholding.AddEditHoldingUiState
import com.sahil.portfolioanalyzer.ui.feature.addholding.withField
import com.sahil.portfolioanalyzer.ui.theme.PortfolioAnalyzerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test for the stateless Holdings and Add Holding composables. A small in-test state holder
 * stands in for the ViewModels, so the test needs neither Hilt nor a database.
 */
@RunWith(AndroidJUnit4::class)
class HoldingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyState_isShown_andAddingAHoldingShowsItInTheList() {
        var holdings by mutableStateOf(emptyList<Holding>())
        var showForm by mutableStateOf(false)
        var form by mutableStateOf(AddEditHoldingUiState())

        composeRule.setContent {
            PortfolioAnalyzerTheme(darkTheme = false) {
                if (showForm) {
                    AddEditHoldingContent(
                        state = form,
                        onEvent = { event ->
                            when (event) {
                                is AddEditHoldingEvent.FieldChanged ->
                                    form = form.copy(draft = form.draft.withField(event.field, event.value))
                                is AddEditHoldingEvent.AssetTypeChanged ->
                                    form = form.copy(draft = form.draft.copy(assetType = event.type))
                                AddEditHoldingEvent.Save -> {
                                    val draft = form.draft
                                    holdings = holdings + Holding(
                                        id = holdings.size + 1L,
                                        name = draft.name,
                                        symbol = draft.symbol.ifBlank { null },
                                        assetType = draft.assetType,
                                        quantity = UpsertHoldingUseCase.parseNumber(draft.quantity) ?: 0.0,
                                        avgBuyPrice = UpsertHoldingUseCase.parseNumber(draft.avgBuyPrice) ?: 0.0,
                                        currentPrice = UpsertHoldingUseCase.parseNumber(draft.currentPrice) ?: 0.0,
                                        sector = null,
                                        updatedAt = 0L,
                                    )
                                    showForm = false
                                }
                                AddEditHoldingEvent.ErrorShown -> Unit
                            }
                        },
                        onBack = { showForm = false },
                    )
                } else {
                    HoldingsContent(
                        state = HoldingsUiState(
                            isLoading = false,
                            holdings = holdings,
                            totalCount = holdings.size,
                            visibleValue = holdings.sumOf { it.currentValue },
                            availableTypes = holdings.map { it.assetType }.distinct(),
                        ),
                        onEvent = {},
                        onAddManually = { showForm = true },
                        onImportScreenshot = {},
                        onHoldingClick = {},
                    )
                }
            }
        }

        // Empty state with its call to action.
        composeRule.onNodeWithTag("holdings_empty").assertIsDisplayed()
        composeRule.onNodeWithText("No holdings yet").assertIsDisplayed()
        composeRule.onNodeWithText("ADD HOLDING").performClick()

        // Fill in the form and save.
        composeRule.onNodeWithTag("field_name").performTextInput("Infosys")
        composeRule.onNodeWithTag("field_symbol").performTextInput("INFY")
        composeRule.onNodeWithTag("field_quantity").performTextInput("10")
        composeRule.onNodeWithTag("field_avg_buy_price").performTextInput("1450")
        composeRule.onNodeWithTag("field_current_price").performTextInput("1610")
        composeRule.onNodeWithTag("save_holding").performClick()

        // The new holding is listed.
        composeRule.onNodeWithTag("holdings_list").assertIsDisplayed()
        composeRule.onNodeWithText("Infosys").assertIsDisplayed()
        composeRule.onNodeWithText("1 of 1", substring = true).assertIsDisplayed()
    }
}
