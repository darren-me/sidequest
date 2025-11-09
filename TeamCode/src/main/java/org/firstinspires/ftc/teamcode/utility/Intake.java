package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake extends util {
    private final DcMotor intakeMotor;

    private final double slow = 0.3; // adjust later
    private final double fast = 0.9;
    private boolean isFast = false;

    public Intake(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap,telemetry);
        intakeMotor = hardwareMap.get(DcMotor.class, "intake"); // map name
    }

    public void setFast() {
        isFast = true;
    }

    public void setSlow() {
        isFast = false;
    }

    public void startIntake(boolean forward) {
        double power;

        if (isFast) {
            power = fast;
        } else {
            power = slow;
        }

        if (forward) {
            intakeMotor.setPower(power);
        } else {
            intakeMotor.setPower(-power);
        }
    }

    // this might not be used unless in special cases
    public void stopMotor() {
        intakeMotor.setPower(0);
    }
}

