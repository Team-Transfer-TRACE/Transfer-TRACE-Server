package org.sopt.trace.domain.health.service;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.sopt.trace.global.code.CommonErrorCode;
import org.sopt.trace.global.exception.BusinessException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {
    private final DataSource dataSource;

    public void checkDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(1)) {
                return;
            }
        } catch (SQLException exception) {
            throw new BusinessException(CommonErrorCode.SERVICE_UNAVAILABLE, exception);
        }
        throw new BusinessException(CommonErrorCode.SERVICE_UNAVAILABLE);
    }
}
