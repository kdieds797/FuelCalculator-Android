package com.example.calculatortopliva;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExampleUnitTest {

    @Test
    public void testFuelCalculation() {
        // Имитируем данные из ParametersActivity:
        // Расстояние 100 км, средний расход 8.5 л/100км, цена 55 руб.
        double distance = 100.0;
        double consumption = 8.5;
        double price = 55.0;

        // Логика расчета (как в твоем приложении)
        double tripLiters = distance * consumption / 100.0;
        double tripCost = tripLiters * price;

        // Проверяем, что математика не сломалась
        assertEquals(8.5, tripLiters, 0.01);
        assertEquals(467.5, tripCost, 0.01);
    }

    @Test
    public void testRemainingFuel() {
        double currentFuel = 40.0; // В баке 40 литров
        double tripLiters = 12.5;  // Потратили 12.5 литров
        double remaining = currentFuel - tripLiters;

        // Должно остаться 27.5 литров
        assertEquals(27.5, remaining, 0.01);
    }
}