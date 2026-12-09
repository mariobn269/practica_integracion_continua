package com.iescastelar.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.iescastelar.Calculadora;

class CalculadoraTest {
    final Calculadora calculadora = new Calculadora();

    @Test
    void sumarDosNumerosPositivos() {
        assertEquals(5, calculadora.sumar(2, 3));
    }
}

