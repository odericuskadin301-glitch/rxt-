package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.QUERY.FinanceQuery;
import com.gdlr.model.VO.*;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 融资服务：M10 用户端（M10-01 ~ M10-15）与 M11 银行端（M11-01 ~ M11-08）。
 */
public interface FinanceService {

    /* ---------------- M10 用户端 ---------------- */

    List<BankVO> banks(String keyword);

    BankVO bankDetail(String id);

    List<FinanceProductVO> bankProducts(String id);

    FinanceVO create(@Valid FinanceCreateForm form);

    PageResult<FinanceVO> myPage(FinancePageForm form);

    FinanceVO detail(String id);

    FinanceVO modify(String id, FinanceModForm form);

    void withdraw(String id, String reason);

    PageResult<FinanceVO> byUser(String userId, FinancePageForm form);

    FinanceMaterialVO uploadMaterial(String id, FinanceMaterialUploadForm form);

    List<FinanceMaterialVO> materials(String id);

    void deleteMaterial(String id, String materialId);

    List<FinanceProgressVO> progress(String id);

    List<MatchVO> match(String financeId, Integer limit);

    FinanceCountVO myCount();

    /* ---------------- M11 银行端 ---------------- */

    StatisticsVO bankStatistics();

    PageResult<FinanceVO> bankPage(BankFinancePageForm form);

    FinanceVO bankFinanceDetail(String id);

    FinanceVO review(String id, @Valid FinanceReviewForm form);

    void bankDelete(String id, String reason);

    List<MatchVO> bankMatch(String productId, Integer limit);

    BankVO bankProfile();

    BankVO updateBankProfile(@Valid BankProfileForm form);

    /* ---------------- M12-12 平台融资监管 ---------------- */

    /**
     * 管理员查看平台全部融资申请，可按状态、银行、关键词与时间区间筛选。
     */
    PageResult<FinanceVO> adminFinancesPage(FinanceQuery query);
}
