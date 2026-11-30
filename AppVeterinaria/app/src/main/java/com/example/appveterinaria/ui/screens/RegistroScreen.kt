package com.example.appveterinaria.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appveterinaria.data.model.Cliente
import com.example.appveterinaria.data.model.Mascota
import com.example.appveterinaria.ui.components.AvisoEstadoAnimado
import com.example.appveterinaria.ui.components.IndicadorProgresoCard
import com.example.appveterinaria.ui.theme.AmberTextDark
import com.example.appveterinaria.ui.theme.AppVeterinariaTheme
import com.example.appveterinaria.ui.theme.BorderWarm
import com.example.appveterinaria.ui.theme.CanvasCream
import com.example.appveterinaria.ui.theme.EmeraldBrand
import com.example.appveterinaria.ui.theme.EmeraldTextDark
import com.example.appveterinaria.ui.theme.StoneDark
import com.example.appveterinaria.ui.theme.StoneMuted
import com.example.appveterinaria.ui.theme.SurfaceTabTrack
import com.example.appveterinaria.ui.theme.SurfaceWarmLow
import com.example.appveterinaria.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    totalClientes: Int,
    totalMascotas: Int,
    totalPedidos: Int,
    ultimoCliente: String,
    clientes: List<Cliente>,
    mascotas: List<Mascota>,
    cargando: Boolean,
    mensajeCarga: String,
    mensajeEstado: String,
    esErrorMensaje: Boolean,
    onRegistrarNuevo: (
        nombreDueno: String,
        correo: String,
        telefono: String,
        direccion: String,
        contrasenia: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: String,
        onExito: () -> Unit
    ) -> Unit,
    onAgregarMascotaExistente: (
        clienteId: String,
        nombreMascota: String,
        especie: String,
        raza: String,
        edad: String,
        onExito: () -> Unit
    ) -> Unit,
    onLimpiarMensaje: () -> Unit,
    onIrAProductos: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Modo: "nuevo" (nuevo dueño + mascota) o "existente" (agregar otra mascota a dueño ya registrado)
    var modoRegistro by rememberSaveable { mutableStateOf("nuevo") }
    var clienteExistenteId by rememberSaveable { mutableStateOf(clientes.firstOrNull()?.id.orEmpty()) }
    var menuDuenoExpandido by remember { mutableStateOf(false) }

    LaunchedEffect(clientes) {
        if (clientes.none { it.id == clienteExistenteId }) {
            clienteExistenteId = clientes.firstOrNull()?.id.orEmpty()
        }
    }

    var nombreDueno by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var contrasenia by rememberSaveable { mutableStateOf("") }

    var nombreMascota by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("Perro") }
    var raza by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = StoneDark,
        unfocusedTextColor = StoneDark,
        focusedContainerColor = SurfaceWhite,
        unfocusedContainerColor = SurfaceWarmLow,
        focusedBorderColor = EmeraldBrand,
        unfocusedBorderColor = BorderWarm,
        focusedLabelColor = EmeraldTextDark,
        unfocusedLabelColor = StoneMuted
    )

    fun limpiarCampos() {
        nombreDueno = ""
        correo = ""
        telefono = ""
        direccion = ""
        contrasenia = ""
        nombreMascota = ""
        raza = ""
        edad = ""
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(450)),
        exit = fadeOut(animationSpec = tween(300)),
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CanvasCream)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Gestión de Clientes",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = StoneDark
            )
            Text(
                text = "Registra un nuevo dueño o asocia nuevas mascotas a un cliente ya existente sin duplicar datos.",
                fontSize = 12.sp,
                color = StoneMuted
            )

            ResumenSistemaCard(
                totalClientes = totalClientes,
                totalMascotas = totalMascotas,
                totalPedidos = totalPedidos,
                ultimoCliente = ultimoCliente
            )

            // Selector de modo: Nuevo dueño vs Mascota para dueño existente
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceTabTrack, RoundedCornerShape(16.dp))
                    .border(1.dp, BorderWarm, RoundedCornerShape(16.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "nuevo" to "Nuevo dueño",
                    "existente" to "Dueño existente"
                ).forEach { (clave, etiqueta) ->
                    val activo = modoRegistro == clave
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (activo) StoneDark else Color.Transparent)
                            .clickable {
                                modoRegistro = clave
                                onLimpiarMensaje()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = etiqueta,
                            fontSize = 12.sp,
                            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (activo) SurfaceWhite else StoneMuted
                        )
                    }
                }
            }

            // Sección animada para nuevo dueño
            AnimatedVisibility(
                visible = modoRegistro == "nuevo",
                enter = fadeIn(tween(250)) + expandVertically(),
                exit = fadeOut(tween(200)) + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "👤 DATOS DEL DUEÑO (NUEVO CLIENTE)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark
                        )

                        OutlinedTextField(
                            value = nombreDueno,
                            onValueChange = { nombreDueno = it },
                            label = { Text("Nombre completo") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it },
                            label = { Text("Correo electrónico") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = telefono,
                            onValueChange = { telefono = it },
                            label = { Text("Teléfono") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = direccion,
                            onValueChange = { direccion = it },
                            label = { Text("Dirección") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = contrasenia,
                            onValueChange = { contrasenia = it },
                            label = { Text("Contraseña (mín. 4 caracteres)") },
                            supportingText = {
                                Text(
                                    text = "Se protege con hash SHA-256 (no se almacena en texto plano).",
                                    fontSize = 10.sp,
                                    color = StoneMuted
                                )
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )
                    }
                }
            }

            // Sección animada para seleccionar un dueño ya registrado (ExposedDropdownMenuBox)
            AnimatedVisibility(
                visible = modoRegistro == "existente",
                enter = fadeIn(tween(250)) + expandVertically(),
                exit = fadeOut(tween(200)) + shrinkVertically()
            ) {
                val clienteActual = clientes.find { it.id == clienteExistenteId }
                val cantidadMascotasDueno = mascotas.count { it.dueno.id == clienteExistenteId }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "👤 SELECCIONAR DUEÑO REGISTRADO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldTextDark
                        )

                        ExposedDropdownMenuBox(
                            expanded = menuDuenoExpandido,
                            onExpandedChange = { menuDuenoExpandido = it }
                        ) {
                            OutlinedTextField(
                                value = clienteActual?.let { "${it.nombre} (${it.correo})" }
                                    ?: "Sin clientes registrados",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Dueño existente") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Cliente",
                                        tint = EmeraldBrand
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuDuenoExpandido)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                shape = RoundedCornerShape(14.dp),
                                colors = coloresCampo
                            )

                            ExposedDropdownMenu(
                                expanded = menuDuenoExpandido,
                                onDismissRequest = { menuDuenoExpandido = false }
                            ) {
                                clientes.forEach { cliente ->
                                    val totalM = mascotas.count { it.dueno.id == cliente.id }
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = cliente.nombre,
                                                    fontWeight = FontWeight.Bold,
                                                    color = StoneDark
                                                )
                                                Text(
                                                    text = "${cliente.correo} · $totalM mascota(s)",
                                                    fontSize = 11.sp,
                                                    color = StoneMuted
                                                )
                                            }
                                        },
                                        onClick = {
                                            clienteExistenteId = cliente.id
                                            menuDuenoExpandido = false
                                        }
                                    )
                                }
                            }
                        }

                        if (clienteActual != null) {
                            Text(
                                text = "Mascotas actuales de ${clienteActual.nombre}: $cantidadMascotasDueno. La nueva mascota se asociará sin duplicar al cliente.",
                                fontSize = 11.sp,
                                color = EmeraldTextDark,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Datos de la mascota
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderWarm, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🐾 DATOS DE LA MASCOTA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberTextDark
                    )

                    OutlinedTextField(
                        value = nombreMascota,
                        onValueChange = { nombreMascota = it },
                        label = { Text("Nombre de la mascota") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = coloresCampo,
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceTabTrack, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Perro", "Gato", "Otro").forEach { opcion ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (especie == opcion) StoneDark else Color.Transparent)
                                    .clickable { especie = opcion }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opcion,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (especie == opcion) SurfaceWhite else StoneMuted
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = raza,
                            onValueChange = { raza = it },
                            label = { Text("Raza") },
                            modifier = Modifier.weight(1.4f),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = edad,
                            onValueChange = { edad = it },
                            label = { Text("Edad") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = coloresCampo,
                            singleLine = true
                        )
                    }
                }
            }

            // Indicador de progreso animado
            IndicadorProgresoCard(
                cargando = cargando,
                mensajeCarga = mensajeCarga
            )

            // Aviso animado con acción rápida a Productos
            AvisoEstadoAnimado(
                mensaje = mensajeEstado,
                esError = esErrorMensaje,
                onCerrar = onLimpiarMensaje,
                textoAccion = if (!esErrorMensaje && mensajeEstado.isNotBlank()) "Ir a Productos y Pedidos →" else null,
                onAccion = onIrAProductos
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (modoRegistro == "nuevo") {
                            onRegistrarNuevo(
                                nombreDueno,
                                correo,
                                telefono,
                                direccion,
                                contrasenia,
                                nombreMascota,
                                especie,
                                raza,
                                edad
                            ) { limpiarCampos() }
                        } else {
                            onAgregarMascotaExistente(
                                clienteExistenteId,
                                nombreMascota,
                                especie,
                                raza,
                                edad
                            ) {
                                nombreMascota = ""
                                raza = ""
                                edad = ""
                            }
                        }
                    },
                    enabled = !cargando,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand)
                ) {
                    Text(
                        text = if (modoRegistro == "nuevo") "Registrar Cliente" else "Agregar Mascota",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = {
                        limpiarCampos()
                        onLimpiarMensaje()
                    },
                    enabled = !cargando,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Limpiar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = StoneDark
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistroPreview() {
    AppVeterinariaTheme {
        RegistroScreen(
            totalClientes = 2,
            totalMascotas = 2,
            totalPedidos = 2,
            ultimoCliente = "Matías Rojas",
            clientes = emptyList(),
            mascotas = emptyList(),
            cargando = false,
            mensajeCarga = "",
            mensajeEstado = "",
            esErrorMensaje = false,
            onRegistrarNuevo = { _, _, _, _, _, _, _, _, _, _ -> },
            onAgregarMascotaExistente = { _, _, _, _, _, _ -> },
            onLimpiarMensaje = {},
            onIrAProductos = {}
        )
    }
}
