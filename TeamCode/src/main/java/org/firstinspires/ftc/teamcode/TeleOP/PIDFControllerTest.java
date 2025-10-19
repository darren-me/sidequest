package org.firstinspires.ftc.teamcode.TeleOP;
//import org.firstinspires.ftc.teamcode.PIDController.kD;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.RobotLog;
import org.firstinspires.ftc.teamcode.utility.PIDFController;

@TeleOp(name="PIDFControl", group="Test")

public class PIDFControllerTest extends LinearOpMode{
    private DcMotor motor;

    private PIDFController pidfController;
    public static double kP = 0.05;
    public static double kI = 0.005; //0.0000000001;
    public static double kD = 0.0;
    private static final double target_RPM = 1044; //near 120
    private static final double CPR = 1538; //WTF DO I CHANGE THIS TO

    public void runOpMode() {
        motor = hardwareMap.get(DcMotor.class, "motorTest");
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        //PID Coefficient
        PIDFController.PIDCoefficients coefficients = new PIDFController.PIDCoefficients();
        coefficients.kP = kP;
        coefficients.kI = kI;
        coefficients.kD = kD;
        PIDFController pidfController = new PIDFController(coefficients, 0.0, 0.0, 0.0 /*getHoldPower()*/);

        telemetry.addLine("Setup");
        telemetry.update();

        waitForStart();

        double prevPos = motor.getCurrentPosition();
        double prevTime = getRuntime();

        while (opModeIsActive()) {
            double currPos = motor.getCurrentPosition();
            double currTime = getRuntime();

            double delPos = currPos - prevPos;
            double delTime = currTime - prevTime;

            double RevPerMin = (delPos / CPR) / delTime * 60.0;

            pidfController.targetPosition = target_RPM; // target speed in RPM
            double power = pidfController.update(RevPerMin); // measured speed
            motor.setPower(power);

            RobotLog.d("(Eric Test)Target RPM %f", target_RPM);
            RobotLog.d("(Eric Test Current RPM %f", RevPerMin);
            RobotLog.d("(Eric Test)Motor Power %f", power);
            RobotLog.d("(Eric Test)Time: %f", time);

            prevPos = currPos;
            prevTime = currTime;

        } // another class
    }
}
