package org.override.nexus.games.engine.simulation

import org.override.nexus.games.engine.domain.BoxRuntime
import org.override.nexus.games.engine.domain.GameEvent
import org.override.nexus.games.engine.domain.ValueSlotRuntime
import org.override.nexus.games.engine.math.Rect
import kotlin.math.abs

/**
 * Detecta qué caja empujable reposa sobre cada ranura de variable / báscula ([ValueSlotRuntime])
 * y actualiza su valor numérico actual.
 */
class ValueSlotSystem {

    /**
     * Evalúa todas las ranuras [slots] frente a las cajas [boxes].
     * Si hay varias cajas cerca, elige la cuyo centro horizontal esté más próximo al centro de la ranura.
     */
    fun update(
        boxes: List<BoxRuntime>,
        slots: List<ValueSlotRuntime>,
        emit: (GameEvent) -> Unit,
    ) {
        for (slot in slots) {
            val prevBoxId = slot.placedBoxId
            val prevValue = slot.currentValue

            val matchedBox = boxes
                .filter { box -> footSensor(box.bounds).overlaps(slot.def.rect) }
                .minByOrNull { box -> abs(box.bounds.centerX - slot.def.rect.centerX) }

            val newBoxId = matchedBox?.def?.id
            val newValue = matchedBox?.def?.value ?: slot.def.defaultValue

            slot.placedBoxId = newBoxId
            slot.currentValue = newValue

            if (newBoxId != prevBoxId || newValue != prevValue) {
                emit(
                    GameEvent.SlotValueChanged(
                        slotId = slot.def.id,
                        variableName = slot.def.variableName,
                        boxId = newBoxId,
                        value = newValue,
                    ),
                )
            }
        }
    }

    /** Franja en la base de la caja para detectar contacto con el plato de la báscula. */
    private fun footSensor(bounds: Rect): Rect = Rect(
        x = bounds.x + 0.08f,
        y = bounds.bottom - 0.2f,
        w = bounds.w - 0.16f,
        h = 0.26f,
    )
}
