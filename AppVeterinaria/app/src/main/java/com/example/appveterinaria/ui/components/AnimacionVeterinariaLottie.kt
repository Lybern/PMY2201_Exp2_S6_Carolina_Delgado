package com.example.appveterinaria.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.appveterinaria.R

/**
 * Reproduce la animación Lottie JSON ubicada en res/raw/anim_veterinaria.json.
 * Si deseas cambiarla por cualquier animación gratuita descargada de LottieFiles,
 * solo reemplaza el archivo anim_veterinaria.json en res/raw/.
 */
@Composable
fun AnimacionVeterinariaLottie(
    modifier: Modifier = Modifier
) {
    val composicion by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.anim_veterinaria)
    )
    val progreso by animateLottieCompositionAsState(
        composition = composicion,
        iterations = LottieConstants.IterateForever
    )

    LottieAnimation(
        composition = composicion,
        progress = { progreso },
        modifier = modifier
    )
}
