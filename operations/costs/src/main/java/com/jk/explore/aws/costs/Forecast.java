package com.jk.explore.aws.costs;

import software.amazon.awssdk.services.budgets.model.Notification;
import software.amazon.awssdk.services.budgets.model.NotificationType;

/**
 * This class plays the part of AWS Budgets that looks ahead. The stand-in keeps the limit, but nothing is ever spent there.
 * It simply goes on in a straight line. The real one also looks at earlier months.
 */
record Forecast(double limit, int day, int daysInMonth, double spent) {

    double endOfMonth() {
        return spent / day * daysInMonth;
    }

    boolean rings(Notification call) {
        double money = call.notificationType() == NotificationType.ACTUAL ? spent : endOfMonth();
        return money > limit * call.threshold() / 100;
    }
}
