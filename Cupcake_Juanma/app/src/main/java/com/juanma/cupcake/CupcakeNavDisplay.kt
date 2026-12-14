package com.juanma.cupcake

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.juanma.cupcake.data.DataSource
import com.juanma.cupcake.ui.OrderSummaryScreen
import com.juanma.cupcake.ui.OrderViewModel
import com.juanma.cupcake.ui.SelectOptionScreen
import com.juanma.cupcake.ui.StartOrderScreen
import kotlinx.serialization.Serializable

/**
 * Reto: la misma app Cupcake pero navegando con NavDisplay (Navigation 3).
 * @author Juanma
 */

// Rutas de la app: cada pantalla es una NavKey
@Serializable
data object StartRoute : NavKey

@Serializable
data object FlavorRoute : NavKey

@Serializable
data object PickupRoute : NavKey

@Serializable
data object SummaryRoute : NavKey

// Para saber qué título poner en la barra de arriba
private fun screenOf(route: NavKey): CupcakeScreen = when (route) {
    FlavorRoute -> CupcakeScreen.Flavor
    PickupRoute -> CupcakeScreen.Pickup
    SummaryRoute -> CupcakeScreen.Summary
    else -> CupcakeScreen.Start
}

@Composable
fun CupcakeAppNavDisplay(
    viewModel: OrderViewModel = viewModel()
) {
    // Pila de pantallas, empieza en StartRoute
    val backStack = rememberNavBackStack(StartRoute)

    Scaffold(
        topBar = {
            CupcakeAppBar(
                currentScreen = screenOf(backStack.last()),
                canNavigateBack = backStack.size > 1,
                navigateUp = { backStack.removeLastOrNull() }
            )
        }
    ) { innerPadding ->
        val uiState by viewModel.uiState.collectAsState()

        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.padding(innerPadding),
            entryProvider = entryProvider {
                entry<StartRoute> {
                    StartOrderScreen(
                        quantityOptions = DataSource.quantityOptions,
                        onNextButtonClicked = {
                            viewModel.setQuantity(it)
                            backStack.add(FlavorRoute)
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(dimensionResource(R.dimen.padding_medium))
                    )
                }
                entry<FlavorRoute> {
                    val context = LocalContext.current
                    SelectOptionScreen(
                        subtotal = uiState.price,
                        onNextButtonClicked = { backStack.add(PickupRoute) },
                        onCancelButtonClicked = { cancelOrder(viewModel, backStack) },
                        options = DataSource.flavors.map { id -> context.resources.getString(id) },
                        onSelectionChanged = { viewModel.setFlavor(it) },
                        modifier = Modifier.fillMaxHeight()
                    )
                }
                entry<PickupRoute> {
                    SelectOptionScreen(
                        subtotal = uiState.price,
                        onNextButtonClicked = { backStack.add(SummaryRoute) },
                        onCancelButtonClicked = { cancelOrder(viewModel, backStack) },
                        options = uiState.pickupOptions,
                        onSelectionChanged = { viewModel.setDate(it) },
                        modifier = Modifier.fillMaxHeight()
                    )
                }
                entry<SummaryRoute> {
                    val context = LocalContext.current
                    OrderSummaryScreen(
                        orderUiState = uiState,
                        onCancelButtonClicked = { cancelOrder(viewModel, backStack) },
                        onSendButtonClicked = { subject: String, summary: String ->
                            sendOrder(context, subject, summary)
                        },
                        modifier = Modifier.fillMaxHeight()
                    )
                }
            }
        )
    }
}

// Cancelar: borra el pedido y vuelve a la primera pantalla
private fun cancelOrder(viewModel: OrderViewModel, backStack: NavBackStack<NavKey>) {
    viewModel.resetOrder()
    while (backStack.size > 1) {
        backStack.removeLastOrNull()
    }
}

// Compartir el pedido con otra app (correo, WhatsApp...)
private fun sendOrder(context: Context, subject: String, summary: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.new_cupcake_order))
    )
}
