package com.kidart.princess.tracing

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kidart.princess.*
import com.kidart.princess.content.Catalog
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.ui.ComingSoon

@Composable
fun TracingScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Tracing) = ComingSoon({ nav.back() }, stringResource(R.string.back), stringResource(R.string.not_ready))
