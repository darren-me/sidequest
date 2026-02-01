package org.firstinspires.ftc.teamcode.darrenauto_OUTDATED;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;
import org.firstinspires.ftc.teamcode.utility.Intake;

@Autonomous(name="collect", group="Auto scenarios")
public class collect extends LinearOpMode {
    private RobotFunctions auto;
    private Intake intake;

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        auto = new RobotFunctions(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        CRServo servo = hardwareMap.get(CRServo.class, "selector");
        servo.setDirection(DcMotorSimple.Direction.FORWARD);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        intake.setFast();
        intake.startIntake(false);
        AnalogInput servoInfo = hardwareMap.get(AnalogInput.class, "selectorInfo");

        //axonServo.switchNextPosition(servo, servoInfo, telemetry, 1);

        if (opModeIsActive()) {
            //auto.beginCollect(this, 1000000000);
            auto.ballTrackerV2.getBalls(this,auto,3);
        }
    }
}
