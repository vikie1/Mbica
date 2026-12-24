package io.vikie1.github.mbica.data.dto

import android.net.Uri
import androidx.annotation.StringRes

data class Source (
    @StringRes val sourceName: Int,
    val sourceImg: Uri
)