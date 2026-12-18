package com.shopchain.application.usecase;

import com.shopchain.application.dto.DashboardDto;
import com.shopchain.domain.exception.ShopException;

public interface ReportUseCase {
    DashboardDto dashboard() throws ShopException;
}
