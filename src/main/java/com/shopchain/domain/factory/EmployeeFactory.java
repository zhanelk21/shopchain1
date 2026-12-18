package com.shopchain.domain.factory;

import com.shopchain.domain.entity.*;
import java.math.BigDecimal;

/** Factory Method паттерні: лауазымға сәйкес қызметкер объектісін жасайды. */
public final class EmployeeFactory {
    private EmployeeFactory() { }

    public static Employee create(EmployeeRole role, String fullName, String phone, Long branchId, BigDecimal salary) {
        return switch (role) {
            case CASHIER -> new Cashier(fullName, phone, branchId, salary);
            case MANAGER -> new Manager(fullName, phone, branchId, salary);
            case STOREKEEPER -> new Storekeeper(fullName, phone, branchId, salary);
        };
    }
}
