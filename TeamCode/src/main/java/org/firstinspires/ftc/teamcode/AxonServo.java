package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class AxonServo { // Axon servo utility
    private final double[] positions = {0.688, 1.775, 2.894};
    private int index = 0;

    public void initServoAnalog(CRServo servo, AnalogInput ai) {
        // VERY important servo function, since axon servos do not start tracking voltage until  it moves
        servo.setDirection(DcMotorSimple.Direction.FORWARD);
        servo.setPower(0);
    }

    public void servoRotate(CRServo servo, AnalogInput ai, double angle, double speed) {
        if (angle < 360 && angle > -360) {
            DcMotorSimple.Direction direction;
            if (Math.signum(angle) == -1) {
                direction = DcMotorSimple.Direction.FORWARD;
            } else {
                direction = DcMotorSimple.Direction.REVERSE;
            }
            servo.setDirection(direction);
            servo.setPower(speed);
            double startVoltage = ai.getVoltage();
            double targetVoltage =
                    ((startVoltage + ((angle / 360) * 3.3)) % 3.3);
            double currentVoltage = startVoltage;
            while (!(targetVoltage - 0.05 < currentVoltage && currentVoltage < targetVoltage + 0.05)) {
                currentVoltage = getAverageVoltage(ai, 5);
            }
            servo.setPower(0);
        } else {
            int halfRotations = Math.toIntExact(Math.floorDiv(
                    Math.round(angle),
                    180));
            double extra = angle % (halfRotations * 180);
            for (int i = 0; i < halfRotations; i++) {
                servoRotate(servo, ai, 180, speed);
            }
            servoRotate(servo, ai, extra, speed);
        }
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void switchNextPosition(CRServo servo, AnalogInput ai, double speed) {
        double target = positions[index];
        double currentVoltage = getAverageVoltage(ai, 5);

        DcMotorSimple.Direction direction = (target - currentVoltage < 0) ? DcMotorSimple.Direction.FORWARD : DcMotorSimple.Direction.REVERSE;
        servo.setDirection(direction);

        while (Math.abs(getAverageVoltage(ai, 50) - target) > 0.02) {
            servo.setPower(speed);
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            servo.setPower(0);
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        servo.setPower(0);
        index = (index + 1) % positions.length;
    }

    private double getAverageVoltage(AnalogInput ai, int samples) {
        double sum = 0;
        for (int i = 0; i < samples; i++) {
            sum += ai.getVoltage();
        }
        return sum / samples;
    }
}
