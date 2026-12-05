package com.kidart.princess.coloring

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kidart.princess.*
import com.kidart.princess.content.Catalog
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.ui.ComingSoon

@Composable
fun ColoringScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Coloring) = ComingSoon({ nav.back() }, stringResource(R.string.back), stringResource(R.string.not_ready))
