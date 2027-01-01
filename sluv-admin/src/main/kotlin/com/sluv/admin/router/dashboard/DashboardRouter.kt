package com.sluv.admin.router.dashboard

import com.sluv.admin.visit.service.VisitHistoryService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping

@Controller
@RequestMapping("/admin")
class DashboardRouter(
    private val visitHistoryService: VisitHistoryService
) {
    @GetMapping("/dashboard/visit")
    fun getVisitCounts(model: Model): String {
        val visitHistoryCount = visitHistoryService.getVisitHistoryCount()
        model.addAttribute("day", visitHistoryCount.dates)
        model.addAttribute("dailyVisitCount", visitHistoryCount.countGraph)
        return "visit/visit"
    }
}
