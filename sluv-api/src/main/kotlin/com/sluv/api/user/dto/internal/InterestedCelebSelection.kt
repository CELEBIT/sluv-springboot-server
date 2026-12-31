package com.sluv.api.user.dto.internal

import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.NewCeleb

internal data class InterestedCelebSelection(val celebs: List<Celeb>, val newCelebs: List<NewCeleb>)
