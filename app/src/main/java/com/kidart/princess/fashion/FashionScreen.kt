package com.kidart.princess.fashion

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kidart.princess.*
import com.kidart.princess.content.Catalog
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.ui.ComingSoon

@Composable
fun FashionScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Fashion) = ComingSoon({ nav.back() }, stringResource(R.string.back), stringResource(R.string.not_ready))
