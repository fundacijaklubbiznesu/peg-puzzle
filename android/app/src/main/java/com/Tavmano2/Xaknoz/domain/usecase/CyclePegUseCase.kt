package com.Tavmano2.Xaknoz.domain.usecase

import com.Tavmano2.Xaknoz.domain.model.PegCycle
import com.Tavmano2.Xaknoz.domain.model.PegType

class CyclePegUseCase {

    operator fun invoke(pegs: List<List<PegType>>, row: Int, col: Int): List<List<PegType>> {
        return pegs.mapIndexed { r, line ->
            if (r != row) line else line.mapIndexed { c, type ->
                if (c != col) type else PegCycle.next(type)
            }
        }
    }
}
