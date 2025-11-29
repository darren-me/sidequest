package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

// General use hardware items, for ease of access.

public class HardwareInit {
    // hardware initialization
    public final DcMotor fl, fr, bl, br;
    public final DcMotor intakeMotor;
    public final DcMotor roto;
    public final DcMotor transfer;
    public final Servo servoTest;
    public final CRServo selector;
    public final AnalogInput selectorInfo;
    public final IMU imu;
    public final GoBildaPinpointDriver odo;
    public final Telemetry tele;
    public final Limelight3A limelight;
    public LimeLight limeLight;

    public HardwareInit(HardwareMap hardwareMap, Telemetry telemetry) {
        tele = telemetry;

        // motor mapping
        fl = hardwareMap.get(DcMotor.class, "fl");
        fr = hardwareMap.get(DcMotor.class, "fr");
        bl = hardwareMap.get(DcMotor.class, "bl");
        br = hardwareMap.get(DcMotor.class, "br");

        fl.setDirection(DcMotor.Direction.REVERSE);
        bl.setDirection(DcMotor.Direction.FORWARD);
        fr.setDirection(DcMotor.Direction.REVERSE);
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

        transfer = hardwareMap.get(DcMotor.class, "transfer");

        // imu
        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot.LogoFacingDirection logoDirection = RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection = RevHubOrientationOnRobot.UsbFacingDirection.RIGHT;
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(logoDirection, usbDirection);

        IMU.Parameters parameters = new IMU.Parameters(orientationOnRobot);

        imu.initialize(parameters);
        imu.resetYaw();

        // odometry
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();

        // analog
        selectorInfo = hardwareMap.get(AnalogInput.class, "selectorInfo");

        // limelight
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limeLight = new LimeLight(hardwareMap);
    }
}
