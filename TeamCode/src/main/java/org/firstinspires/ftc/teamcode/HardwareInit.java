package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class HardwareInit {
    // hardware initialization
    public final DcMotor fl, fr, bl, br;
    public final DcMotor intakeMotor;
    public final DcMotor roto;
    public final Servo servoTest;
    public final CRServo selector;
    public final AnalogInput selectorInfo;
    public final IMU imu;
    public final GoBildaPinpointDriver odo;
    public final Telemetry tele;

    public HardwareInit(HardwareMap hardwareMap, Telemetry telemetry) {
        tele = telemetry;

        // motor mapping
        fl = hardwareMap.get(DcMotor.class, "fl");
        fr = hardwareMap.get(DcMotor.class, "fr");
        bl = hardwareMap.get(DcMotor.class, "bl");
        br = hardwareMap.get(DcMotor.class, "br");

        fl.setDirection(DcMotor.Direction.REVERSE);
        bl.setDirection(DcMotor.Direction.REVERSE);
        fr.setDirection(DcMotor.Direction.FORWARD);
        br.setDirection(DcMotor.Direction.FORWARD);

        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // non-drivetrain motors and servos
        selector = hardwareMap.get(CRServo.class, "selector");
        selector.setDirection(DcMotorSimple.Direction.FORWARD);

        servoTest = hardwareMap.get(Servo.class, "servoTest");

        roto = hardwareMap.get(DcMotor.class, "turretMotor");

        intakeMotor = hardwareMap.get(DcMotor.class, "intake"); // map name

        // imu
        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot.LogoFacingDirection logoDirection = RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection = RevHubOrientationOnRobot.UsbFacingDirection.RIGHT;
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(logoDirection, usbDirection);


        tele.addLine("pass1");
        tele.update();

        IMU.Parameters parameters = new IMU.Parameters(orientationOnRobot);

        tele.addLine("pass2");
        tele.update();

        imu.initialize(parameters);
        imu.resetYaw();

        tele.addLine("pass3");
        tele.update();

        // odometry
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();

        tele.addLine("pass4");
        tele.update();

        // analog
        selectorInfo = hardwareMap.get(AnalogInput.class, "selectorInfo");

        tele.addLine("pass5");
        tele.update();

        tele.addLine("pass6");
        tele.update();
    }
}
