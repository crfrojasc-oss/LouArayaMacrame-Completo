package com.example.louarayamacrame.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Texture
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.louarayamacrame.model.CustomRequest
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import com.example.louarayamacrame.ui.theme.PurplePrimary
import com.example.louarayamacrame.ui.theme.PurpleSurface
import com.example.louarayamacrame.ui.viewmodel.AuthViewModel
import com.example.louarayamacrame.ui.viewmodel.CatalogViewModel
import com.example.louarayamacrame.ui.viewmodel.RequestViewModel
import com.example.louarayamacrame.data.remote.apiErrorMessage
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

private val allowedEventTypes = listOf("Matrimonio", "Festival", "Hogar / Decoración", "Otro")

private fun mapCategoryToEventType(category: String): String {
    val lower = category.trim().lowercase(Locale.ROOT)
    return when {
        lower.contains("matrimonio") || lower.contains("boda") -> "Matrimonio"
        lower.contains("festival") -> "Festival"
        lower.contains("interior") || lower.contains("hogar") || lower.contains("decoraci") -> "Hogar / Decoración"
        else -> "Otro"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRequestScreen(
    authViewModel: AuthViewModel,
    requestViewModel: RequestViewModel,
    catalogViewModel: CatalogViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val activeUser by authViewModel.activeUser.collectAsState()
    val products by catalogViewModel.products.collectAsState()

    val user = activeUser ?: UserProfile(
        id = "user_guest",
        name = "Cliente General",
        alias = "cliente",
        email = "cliente@mail.com",
        passwordHash = "",
        role = UserRole.CLIENTE
    )

    var selectedProduct by remember { mutableStateOf<MacrameProduct?>(null) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    var eventType by remember { mutableStateOf("Matrimonio") }
    var dimensions by remember { mutableStateOf("") }
    var materialPreference by remember { mutableStateOf("") }
    var colorPalette by remember { mutableStateOf("") }
    var requiredDate by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var createdRequest by remember { mutableStateOf<CustomRequest?>(null) }
    val coroutineScope = rememberCoroutineScope()

    if (createdRequest != null) {
        val req = createdRequest!!
        AlertDialog(
            onDismissRequest = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PurplePrimary,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "¡Solicitud Registrada!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Tu cotización fue asignada con el Folio ${req.folio}.\nRecibirás actualizaciones de estado y confirmación de presupuesto en la app.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        createdRequest = null
                        onNavigateToHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("Ver Historial de Solicitudes")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Solicitud de Personalización",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = "Ver Historial de Cotizaciones",
                            tint = PurplePrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Botón directo al Historial de Cotizaciones del Cliente
                OutlinedButton(
                    onClick = onNavigateToHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ver Mi Historial de Cotizaciones",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurplePrimary
                    )
                }

                // Info Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PurpleSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Describe tu proyecto artesanal a medida (arcos, backdrops, tapices) y enviaremos una propuesta de presupuesto personalizada.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }

                errorMessage?.let { err ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Form Fields - Menú Desplegable de Producto del Catálogo
                ExposedDropdownMenuBox(
                    expanded = isDropdownExpanded,
                    onExpandedChange = { isDropdownExpanded = !isDropdownExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    OutlinedTextField(
                        value = selectedProduct?.let { "${it.name} (${it.category})" } ?: "Selecciona un producto del catálogo...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Producto de Interés del Catálogo *", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = PurplePrimary) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary)
                    )

                    ExposedDropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Diseño a Medida / Personalizado", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Cotización personalizada sin producto base", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = {
                                selectedProduct = null
                                isDropdownExpanded = false
                            }
                        )

                        products.forEach { prod ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("${prod.category} • \$${String.format(Locale.US, "%.0f", prod.price)} CLP", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    selectedProduct = prod
                                    eventType = mapCategoryToEventType(prod.category)
                                    if (prod.dimensions.isNotBlank()) dimensions = prod.dimensions
                                    if (prod.materials.isNotBlank()) materialPreference = prod.materials
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Tipo de Evento o Destino *", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    allowedEventTypes.forEach { typeOption ->
                        FilterChip(
                            selected = eventType == typeOption,
                            onClick = { eventType = typeOption },
                            label = { Text(typeOption, fontSize = 9.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PurplePrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = dimensions,
                    onValueChange = { dimensions = it },
                    label = { Text("Medidas / Dimensiones Aproximadas *", fontSize = 12.sp) },
                    placeholder = { Text("Ej. 220cm alto x 180cm ancho", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.Straighten, contentDescription = null, tint = PurplePrimary) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary)
                )

                OutlinedTextField(
                    value = materialPreference,
                    onValueChange = { materialPreference = it },
                    label = { Text("Preferencia de Material", fontSize = 12.sp) },
                    placeholder = { Text("Ej. Algodón 100% natural 5mm, Argollas de roble", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.Texture, contentDescription = null, tint = PurplePrimary) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary)
                )

                OutlinedTextField(
                    value = colorPalette,
                    onValueChange = { colorPalette = it },
                    label = { Text("Paleta de Colores Preferida", fontSize = 12.sp) },
                    placeholder = { Text("Ej. Crema, Terracota y Detalles Morados", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.ColorLens, contentDescription = null, tint = PurplePrimary) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary)
                )

                OutlinedTextField(
                    value = requiredDate,
                    onValueChange = { requiredDate = it },
                    label = { Text("Fecha Requerida de Entrega *", fontSize = 12.sp) },
                    placeholder = { Text("Ej. 20 de Diciembre 2024", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PurplePrimary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary)
                )

                OutlinedTextField(
                    value = comments,
                    onValueChange = { comments = it },
                    label = { Text("Observaciones / Detalles Adicionales", fontSize = 12.sp) },
                    placeholder = { Text("Ubicación del evento, condiciones de montaje, etc.", fontSize = 11.sp) },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary)
                )

                Button(
                    onClick = {
                        if (eventType.isBlank() || dimensions.isBlank() || requiredDate.isBlank()) {
                            errorMessage = "Por favor completa el tipo de evento, dimensiones y fecha requerida."
                        } else {
                            errorMessage = null
                            isLoading = true
                            coroutineScope.launch {
                                try {
                                    createdRequest = requestViewModel.createRequest(
                                        user = user,
                                        eventType = eventType,
                                        dimensions = dimensions,
                                        materialPreference = materialPreference.ifBlank { "Algodón ecocertificado 100% natural" },
                                        colorPalette = colorPalette.ifBlank { "Tonos tierra y acentos morados" },
                                        requiredDate = requiredDate,
                                        comments = comments
                                    )
                                } catch (error: CancellationException) {
                                    throw error
                                } catch (error: Exception) {
                                    errorMessage = apiErrorMessage(error)
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary,
                        contentColor = Color.White,
                        disabledContainerColor = PurplePrimary.copy(alpha = 0.65f),
                        disabledContentColor = Color.White
                    )
                ) {
                    if (isLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Enviando cotización...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text("Enviar Solicitud de Cotización", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
