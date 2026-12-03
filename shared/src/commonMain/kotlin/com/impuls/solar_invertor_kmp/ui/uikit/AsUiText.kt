package com.impuls.solar_invertor_kmp.ui.uikit

import com.impuls.solar_invertor_kmp.domain.utils.DataError
import com.impuls.solar_invertor_kmp.domain.utils.Result
import solar_invertor_kmp.shared.generated.resources.Res
import solar_invertor_kmp.shared.generated.resources.error_autorization
import solar_invertor_kmp.shared.generated.resources.no_internet
import solar_invertor_kmp.shared.generated.resources.read_error_data
import solar_invertor_kmp.shared.generated.resources.request_timeout
import solar_invertor_kmp.shared.generated.resources.serialization_error
import solar_invertor_kmp.shared.generated.resources.server_error
import solar_invertor_kmp.shared.generated.resources.unknown_error
import solar_invertor_kmp.shared.generated.resources.write_error_data

fun DataError.asUiText(): UiText {
    return when (this) {
        is DataError.Network.ServerMessage -> UiText.DynamicString(this.message)

        DataError.Network.SERVER_ERROR -> UiText.Resource(Res.string.server_error)
        DataError.Network.UNKNOWN -> UiText.Resource(Res.string.unknown_error)
        DataError.Network.UNAUTHORIZED -> UiText.Resource(Res.string.error_autorization)
        DataError.Network.FORBIDDEN -> UiText.Resource(Res.string.error_autorization)
        DataError.Network.NOT_FOUND -> UiText.Resource(Res.string.unknown_error)
        DataError.Network.PAYLOAD_TOO_LARGE -> UiText.Resource(Res.string.server_error)
        DataError.Network.TOO_MANY_REQUESTS -> UiText.Resource(Res.string.request_timeout)
        DataError.Network.NO_INTERNET -> UiText.Resource(Res.string.no_internet)
        DataError.Network.SERIALIZATION_ERROR -> UiText.Resource(Res.string.serialization_error)
        DataError.Network.REQUEST_TIMEOUT -> UiText.Resource(Res.string.request_timeout)

        DataError.Local.READ_ERROR -> UiText.Resource(Res.string.read_error_data)
        DataError.Local.WRITE_ERROR -> UiText.Resource(Res.string.write_error_data)
        DataError.Local.CORRUPTED_DATA -> UiText.Resource(Res.string.read_error_data)
        DataError.Local.DISK_FULL -> UiText.Resource(Res.string.write_error_data)
        DataError.Local.NOT_FOUND -> UiText.Resource(Res.string.unknown_error)
        DataError.Local.UNKNOWN -> UiText.Resource(Res.string.unknown_error)
    }
}

fun <T> Result.Error<DataError>.asErrorUiText(): UiText {
    return error.asUiText()
}
