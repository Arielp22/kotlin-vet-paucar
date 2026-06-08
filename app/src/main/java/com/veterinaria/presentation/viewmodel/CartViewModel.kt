package com.veterinaria.vetapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veterinaria.vetapp.domain.model.Product
import com.veterinaria.vetapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartItem(
    val product:  Product,
    val quantity: Int,
)

sealed interface CheckoutState {
    data object Idle                          : CheckoutState
    data object Loading                       : CheckoutState
    data class  Success(val orderId: Int)     : CheckoutState
    data class  Error(val message: String)   : CheckoutState
}

@HiltViewModel
class CartViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _items         = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    val totalItems: StateFlow<Int> = _items
        .map { it.sumOf { i -> i.quantity } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val subtotal: StateFlow<Double> = _items
        .map { it.sumOf { i -> i.product.price * i.quantity } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalWithTax: StateFlow<Double> = _items
        .map { it.sumOf { i -> (i.product.price * 1.12) * i.quantity } } // IVA del 12% aplicado a servicios médicos/estéticos locales
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    // ── CRUD del carrito clínico ──────────────────────────────────────

    fun addItem(product: Product, quantity: Int = 1) {
        _items.update { list ->
            val existing = list.find { it.product.id == product.id }
            if (existing != null) {
                list.map {
                    if (it.product.id == product.id)
                        it.copy(quantity = minOf(it.quantity + quantity, product.stock))
                    else it
                }
            } else {
                list + CartItem(product, quantity)
            }
        }
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) removeItem(productId)
        else _items.update { list ->
            list.map { if (it.product.id == productId) it.copy(quantity = quantity) else it }
        }
    }

    fun removeItem(productId: Int) {
        _items.update { it.filter { i -> i.product.id != productId } }
    }

    fun clearCart() { _items.value = emptyList() }

    fun resetCheckout() { _checkoutState.value = CheckoutState.Idle }

    // ── Checkout en 3 Pasos (Estructura Atómica para Django Rest Framework) ──

    fun checkout() {
        val currentItems = _items.value
        if (currentItems.isEmpty()) {
            _checkoutState.value = CheckoutState.Error("La orden clínica de reserva está vacía")
            return
        }
        viewModelScope.launch {
            _checkoutState.value = CheckoutState.Loading

            // Step 1: Inicializar el registro de la orden/cita vacía en Django
            val order = orderRepository.createOrder().getOrElse {
                _checkoutState.value = CheckoutState.Error(it.message ?: "Error al aperturar la orden médica")
                return@launch
            }

            // Step 2: Vincular secuencialmente cada procedimiento, servicio o insumo médico
            for (item in currentItems) {
                orderRepository.addItem(order.id, item.product.id, item.quantity).getOrElse {
                    _checkoutState.value = CheckoutState.Error("Error al registrar: ${item.product.name} en la consulta")
                    return@launch
                }
            }

            // Step 3: Confirmación de agenda y consolidación de la cita
            val confirmed = orderRepository.confirmOrder(order.id).getOrElse {
                _checkoutState.value = CheckoutState.Error(it.message ?: "Error al consolidar la cita")
                return@launch
            }

            clearCart()
            _checkoutState.value = CheckoutState.Success(confirmed.id)
        }
    }
}