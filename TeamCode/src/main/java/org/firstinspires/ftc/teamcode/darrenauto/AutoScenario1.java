package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.RobotFunctions;
import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.BallColorDetection;
import org.firstinspires.ftc.teamcode.AxonServo;

@Autonomous(name="Scenario 1", group="Auto scenarios")
public class AutoScenario1 extends LinearOpMode {
    private RobotFunctions auto;
    private Intake intake;
    private BallColorDetection color;
    private AxonServo axonServo;

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        auto = new RobotFunctions(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        color = new BallColorDetection(hardwareMap);
        CRServo servo = hardwareMap.get(CRServo.class, "selector");
        servo.setDirection(DcMotorSimple.Direction.FORWARD);

        axonServo = new AxonServo();


        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        intake.setFast();
        intake.startIntake(false);
        AnalogInput servoInfo = hardwareMap.get(AnalogInput.class, "selectorInfo");

        axonServo.initServoAnalog(servo, servoInfo);
        axonServo.switchNextPosition(servo, servoInfo, telemetry, 1);
        double turned = 0;
        while (opModeIsActive()) {
            // auto.startMotors(0.5);
            //if (color.getColor(100, 0) != 0) {
                //servo.servoRotate("selector", 120);
            //}
            //auto.startMotors(0.3);
            if (color.getColor(10, 0) != 0 & turned < 2) {
                axonServo.switchNextPosition(servo, servoInfo, telemetry, 1);
                turned++;
                //auto.stopMotors();
//                try {
//                    Thread.sleep(500);
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                }
                //auto.startMotors(0.2);
            }
            telemetry.addData("Servo voltage", servoInfo.getVoltage());
            telemetry.update();
        }
    }
}
