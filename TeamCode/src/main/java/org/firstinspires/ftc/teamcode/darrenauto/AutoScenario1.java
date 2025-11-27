package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.RobotFunctions;
import org.firstinspires.ftc.teamcode.utility.Intake;

@Autonomous(name="Scenario 1", group="Auto scenarios")
public class AutoScenario1 extends LinearOpMode {
    private RobotFunctions auto;
    private Intake intake;
    private Servo servoTest;
    private Boolean input = true;
    private DcMotor transfer;
    private DcMotor IN;
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        auto = new RobotFunctions(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            transfer.setPower(1);
        }

    }
}
