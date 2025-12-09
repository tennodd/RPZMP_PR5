package com.example.reliabilitycalculator

import kotlin.math.pow

object ReliabilityCalculator {

    // Table 3.1 - Reliability indicators for overhead lines
    data class LineReliability(
        val name: String,
        val omega: Double,  // failures per year per km
        val tV: Double,     // recovery time (hours)
        val mu: Double,     // planned repair rate per km per year
        val tP: Double      // planned repair duration (hours)
    )

    val lineTable = mapOf(
        "ПЛ-110 кВ" to LineReliability("ПЛ-110 кВ", 0.007, 10.0, 0.167, 35.0),
        "ПЛ-35 кВ" to LineReliability("ПЛ-35 кВ", 0.02, 8.0, 0.167, 35.0),
        "ПЛ-10 кВ" to LineReliability("ПЛ-10 кВ", 0.02, 10.0, 0.167, 35.0),
        "КЛ-10 кВ (траншея)" to LineReliability("КЛ-10 кВ (траншея)", 0.03, 44.0, 1.0, 0.0),
        "КЛ-10 кВ (кабельний канал)" to LineReliability("КЛ-10 кВ (кабельний канал)", 0.005, 17.5, 1.0, 9.0)
    )

    // Table 3.2 - Reliability indicators for electrical equipment substations
    data class EquipmentReliability(
        val name: String,
        val omega: Double,  // failures per year
        val tV: Double,     // recovery time (hours)
        val mu: Double,     // planned repair rate per year
        val tP: Double      // planned repair duration (hours)
    )

    val equipmentTable = mapOf(
        "Т-110 кВ" to EquipmentReliability("Т-110 кВ", 0.015, 100.0, 1.0, 43.0),
        "Т-35 кВ" to EquipmentReliability("Т-35 кВ", 0.02, 80.0, 1.0, 28.0),
        "Т-10 кВ (кабельна мережа 10 кВ)" to EquipmentReliability("Т-10 кВ (кабельна мережа)", 0.005, 60.0, 0.5, 10.0),
        "Т-10 кВ (повітряна мережа 10 кВ)" to EquipmentReliability("Т-10 кВ (повітряна мережа)", 0.05, 60.0, 0.5, 10.0),
        "В-110 кВ (елегазовий)" to EquipmentReliability("В-110 кВ (елегазовий)", 0.01, 30.0, 0.1, 30.0),
        "В-10 кВ (малооливний)" to EquipmentReliability("В-10 кВ (малооливний)", 0.02, 15.0, 0.33, 15.0),
        "В-10 кВ (вакуумний)" to EquipmentReliability("В-10 кВ (вакуумний)", 0.01, 15.0, 0.33, 15.0),
        "Збірні шини 10 кВ на 1 приєднання" to EquipmentReliability("Збірні шини 10 кВ", 0.03, 2.0, 0.167, 5.0),
        "АБ-0.38 кВ" to EquipmentReliability("АБ-0.38 кВ", 0.05, 4.0, 0.33, 10.0),
        "ЕД 6, 10 кВ" to EquipmentReliability("ЕД 6, 10 кВ", 0.1, 160.0, 0.5, 0.0),
        "ЕД 0.38 кВ" to EquipmentReliability("ЕД 0.38 кВ", 0.1, 50.0, 0.5, 0.0)
    )

    // Element for reliability calculation
    data class Element(
        val name: String,
        val omega: Double,
        val tV: Double,
        val mu: Double,
        val tP: Double,
        val length: Double = 1.0
    ) {
        val omegaActual = omega * length
        val muActual = mu * length
        val tVActual = tV
        val tPActual = tP
    }

    // Result for single-circuit system
    data class SingleCircuitResult(
        val elements: List<Element>,
        val omegaOc: Double,           // total failure rate
        val tVOc: Double,              // average recovery time
        val kaOc: Double,              // emergency downtime coefficient
        val kpOc: Double               // planned downtime coefficient
    )

    // Result for double-circuit system
    data class DoubleCircuitResult(
        val singleCircuit: SingleCircuitResult,
        val omegaDk: Double,           // double-circuit failure rate
        val tVDk: Double,              // average recovery time
        val omegaSw: Double,           // sectional switch failure rate
        val omegaDs: Double,           // total with sectional switch
        val kaDs: Double               // emergency downtime coefficient
    )

    // Damage calculation result
    data class DamageResult(
        val ka: Double,                // emergency downtime coefficient
        val kp: Double,                // planned downtime coefficient
        val Pm: Double,                // max power (kW)
        val Tm: Double,                // max time (hours)
        val specificDamageEmergency: Double,  // uah/kWh·year
        val specificDamagePlanned: Double,    // uah/kWh·year
        val emergencyUnderdelivery: Double,   // M(Wвел.а) kWh·year
        val plannedUnderdelivery: Double,     // M(Wвел.п) kWh·year
        val totalDamage: Double               // uah
    )


    fun calculateSingleCircuit(elements: List<Element>): SingleCircuitResult {
        // Total failure rate: ω_oc = Σω_i
        val omegaOc = elements.sumOf { it.omegaActual }

        // Average recovery time: t_в.oc = Σ(t_в_i × ω_i) / ω_oc
        val tVOc = if (omegaOc > 0) {
            elements.sumOf { it.tVActual * it.omegaActual } / omegaOc
        } else 0.0

        // Emergency downtime coefficient: k_a.oc = (ω_oc × t_в.oc) / 8760
        val kaOc = (omegaOc * tVOc) / 8760.0

        // Planned downtime coefficient: k_п.oc = 1.2 × (max t_пi) / 8760
        // where max t_пi is the largest planned repair duration among all elements
        val tPMax = elements.maxOfOrNull { it.tPActual } ?: 0.0
        val kpOc = 1.2 * tPMax / 8760.0

        return SingleCircuitResult(elements, omegaOc, tVOc, kaOc, kpOc)
    }

    fun calculateDoubleCircuit(
        circuit1: SingleCircuitResult,
        circuit2: SingleCircuitResult,
        sectionalSwitch: Element
    ): DoubleCircuitResult {
        val ka1 = circuit1.kaOc
        val ka2 = circuit2.kaOc
        val kp1 = circuit1.kpOc
        val kp2 = circuit2.kpOc
        val omega1 = circuit1.omegaOc
        val omega2 = circuit2.omegaOc
        val tV1 = circuit1.tVOc
        val tV2 = circuit2.tVOc

        // Double-circuit failure rate: ω_дк = ω_1(k_a2 + 0.5k_п2) + ω_2(k_a1 + 0.5k_п1)
        // For identical circuits: ω_дк = 2 × ω × (k_a + 0.5k_п)
        val omegaDk = omega1 * (ka2 + 0.5 * kp2) + omega2 * (ka1 + 0.5 * kp1)

        // Average recovery time: t_в.дк = (t_в1 × t_в2) / (t_в1 + t_в2)
        val tVDk = if (tV1 + tV2 > 0) {
            (tV1 * tV2) / (tV1 + tV2)
        } else 0.0

        // With sectional switch: ω_дс = ω_дк + ω_св
        val omegaSw = sectionalSwitch.omegaActual
        val omegaDs = omegaDk + omegaSw

        // Emergency downtime coefficient: k_a.дс = ω_дс × t_в.дс
        val kaDs = (omegaDs * tVDk) / 8760.0

        return DoubleCircuitResult(circuit1, omegaDk, tVDk, omegaSw, omegaDs, kaDs)
    }

    fun calculateDamage(
        ka: Double,
        kp: Double,
        Pm: Double,
        Tm: Double,
        specificDamageEmergency: Double,
        specificDamagePlanned: Double
    ): DamageResult {
        // Emergency underdelivery: M(W_вел.а) = k_a × P_м × T_м
        val emergencyUnderdelivery = ka * Pm * Tm

        // Planned underdelivery: M(W_вел.п) = k_п × P_м × T_м
        val plannedUnderdelivery = kp * Pm * Tm

        // Total damage: M(З_пер) = З_пер.а × M(W_вел.а) + З_пер.п × M(W_вел.п)
        val totalDamage = specificDamageEmergency * emergencyUnderdelivery +
                         specificDamagePlanned * plannedUnderdelivery

        return DamageResult(
            ka, kp, Pm, Tm,
            specificDamageEmergency, specificDamagePlanned,
            emergencyUnderdelivery, plannedUnderdelivery,
            totalDamage
        )
    }


    fun getControlExampleSingleCircuit(): List<Element> {
        return listOf(
            Element("Масляний вимикач 110 кВ", 0.01, 30.0, 0.1, 30.0),
            Element("ПЛ-110 кВ", 0.007, 10.0, 0.167, 35.0, length = 10.0),
            Element("Трансформатор 110/10 кВ", 0.015, 100.0, 1.0, 43.0),
            Element("Масляний вимикач 10 кВ", 0.02, 15.0, 0.33, 15.0),
            Element("Фідер 10 кВ (6 шт)", 0.03, 2.0, 0.167, 5.0, length = 6.0)
        )
    }

    fun getSectionalSwitch(): Element {
        return Element("Секційний вимикач 10 кВ", 0.02, 15.0, 0.33, 15.0)
    }
}
