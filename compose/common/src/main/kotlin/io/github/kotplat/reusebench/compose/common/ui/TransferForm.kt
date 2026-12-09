package io.github.kotplat.reusebench.compose.common.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.kotplat.reusebench.compose.common.R
import io.github.kotplat.reusebench.core.Card
import io.github.kotplat.reusebench.core.TransferError

@Composable
fun TransferForm(
    selectedCard: Card?,
    phone: String,
    onPhoneChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    formError: TransferError?,
    onPickCard: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onPickCard, modifier = Modifier.fillMaxWidth()) {
            Text(selectedCard?.let { "${it.bank} •••• ${it.last4}" } ?: stringResource(R.string.from_card))
        }
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text(stringResource(R.string.phone_hint)) },
            isError = formError == TransferError.InvalidPhone,
            supportingText = if (formError == TransferError.InvalidPhone) {
                { Text(stringResource(R.string.invalid_phone)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            label = { Text(stringResource(R.string.amount_hint)) },
            isError = formError == TransferError.InvalidAmount,
            supportingText = if (formError == TransferError.InvalidAmount) {
                { Text(stringResource(R.string.invalid_amount)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = onSend, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.send)) }
    }
}
