package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class AxonServo { // Axon servo utility
    public void initServoAnalog(CRServo servo, AnalogInput ai) {
        // VERY important servo function, since axon servos do not start tracking voltage until  it moves
        servoRotate(servo, ai, 5, 0.5);
        servoRotate(servo, ai, -5, 0.5);
    }

    public void servoRotate(CRServo servo, AnalogInput ai, double angle, double speed) {
        // Normal rotation, calculate direction and desired voltage from analog
        if (angle < 360 && angle > -360) {
            DcMotorSimple.Direction direction;
            if (Math.signum(angle) == -1) {
                direction = DcMotorSimple.Direction.FORWARD;
            } else {
                direction = DcMotorSimple.Direction.REVERSE;
            }
            servo.setDirection(direction);
            servo.setPower(speed); // Start servo movement
            double startVoltage = ai.getVoltage();
            double targetVoltage =
                    ((startVoltage + ((angle / 360) * 3.3)) % 3.3 // calculate desired voltage to reach angle
                    );
            double currentVoltage = startVoltage;
            while (!(targetVoltage - 0.05 < currentVoltage && currentVoltage < targetVoltage + 0.05)) {
                currentVoltage = ai.getVoltage();
            }
            servo.setPower(0);
        } else {
            int halfRotations = Math.toIntExact(Math.floorDiv( // idk why floor div can't take an int
                    Math.round(angle),
                    180)); // half rotations to safely rotate how much needed
            double extra = angle % (halfRotations * 180); // how much extra to get to desired angle after half rotations
            for (int i = 0; i < halfRotations; i++) { // recursive function!!
                servoRotate(servo, ai, 180, speed); // turn 180 for how many half rotations there are
            }
            servoRotate(servo, ai, extra, speed); // finish the last bit of turn
        }
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
