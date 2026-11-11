package com.otg.bingo.subscription

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otg.bingo.navigation.BrandingTopBar
import com.otg.bingo.navigation.SystemBackHandler
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun SubscriptionScreen(
    onClose: () -> Unit,
    viewModel: SubscriptionViewModel = koinInject(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsState()
    val subscriptionStatus by viewModel.subscriptionStatus.collectAsState(SubscriptionStatus.NotSubscribed)
    val purchasingPackageId by viewModel.purchasingPackageId.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadOfferings() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SubscriptionViewModel.SubscriptionUiEvent.PurchaseSuccess ->
                    snackbarHostState.showSnackbar("You're all set — thanks for subscribing!")
                SubscriptionViewModel.SubscriptionUiEvent.PurchaseFailed ->
                    snackbarHostState.showSnackbar("Purchase failed, please try again")
                SubscriptionViewModel.SubscriptionUiEvent.RestoreSuccess ->
                    snackbarHostState.showSnackbar("Purchases restored")
                SubscriptionViewModel.SubscriptionUiEvent.RestoreFailed ->
                    snackbarHostState.showSnackbar(
                        "Couldn't restore purchases",
                        duration = SnackbarDuration.Long,
                    )
            }
        }
    }

    SystemBackHandler(onBack = onClose)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            BrandingTopBar {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
        ) {
            if (subscriptionStatus.isActive) {
                Text(
                    "You're subscribed" + if (subscriptionStatus.willRenew) "" else " (not renewing)",
                    style = MaterialTheme.typography.titleMedium,
                )
            } else {
                Text("Go ad-free", style = MaterialTheme.typography.titleMedium)
            }

            when (val state = uiState) {
                SubscriptionViewModel.SubscriptionUiState.Loading ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }

                is SubscriptionViewModel.SubscriptionUiState.Error ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(state.message, style = MaterialTheme.typography.bodyMedium)
                    }

                is SubscriptionViewModel.SubscriptionUiState.Content ->
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.packages, key = { it.identifier }) { subscriptionPackage ->
                            SubscriptionPackageCard(
                                subscriptionPackage = subscriptionPackage,
                                isPurchasing = purchasingPackageId == subscriptionPackage.identifier,
                                enabled = purchasingPackageId == null && !subscriptionStatus.isActive,
                                onSubscribe = { scope.launch { viewModel.purchase(subscriptionPackage.identifier) } },
                            )
                        }
                    }
            }

            TextButton(
                onClick = { scope.launch { viewModel.restorePurchases() } },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Restore purchases")
            }
        }
    }
}

@Composable
private fun SubscriptionPackageCard(
    subscriptionPackage: SubscriptionPackage,
    isPurchasing: Boolean,
    enabled: Boolean,
    onSubscribe: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(subscriptionPackage.title, style = MaterialTheme.typography.titleSmall)
            if (subscriptionPackage.description.isNotBlank()) {
                Text(subscriptionPackage.description, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = onSubscribe,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                if (isPurchasing) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                }
                Text("Subscribe — ${subscriptionPackage.priceFormatted}")
            }
        }
    }
}
