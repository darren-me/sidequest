package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import java.util.Locale;


@Autonomous(name="BasicAuto", group="Testing")
public class BasicAuto extends LinearOpMode{
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    GoBildaPinpointDriver odo;
    double oldTime = 0;

    public void initodometry() {
        // Set motor directions
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        // Only run odometry if available
        try {
            odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
            odo.setOffsets(-84.0, -168.0, DistanceUnit.INCH);
            odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
            odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
            odo.resetPosAndIMU();

            telemetry.addData("Status", "Initialized");
            telemetry.addData("X offset", odo.getXOffset(DistanceUnit.INCH));
            telemetry.addData("Y offset", odo.getYOffset(DistanceUnit.INCH));
            telemetry.addData("Device Version", odo.getDeviceVersion());
            telemetry.addData("Heading Scalar", odo.getYawScalar());
        } catch (Exception e) {
            telemetry.addData("Odometry", "Not Found");
        }
    }
    public void startmove(String direction, float speed) {
        // Place a negative speed to reverse the direction
        if (speed>1.0) {
            speed = 1;
        }
        switch (direction) {
            case "drive":
                frontLeft.setPower(speed);
                frontRight.setPower(speed);
                backLeft.setPower(speed);
                backRight.setPower(speed);
            case "strafe":
                frontLeft.setPower(-speed);
                frontRight.setPower(speed);
                backLeft.setPower(speed);
                backRight.setPower(-speed);
            default:
                RobotLog.d("Cannot move: bad direction");
        }
    }
/*
    public void movedistance(String direction, float speed, float distance) {
        // Same as above, for distance use negative for backward movement
        if (speed>1.0) {
            speed = 1;
        }
        double heading = odo.getHeading(AngleUnit.DEGREES);
        switch (direction) {
            case "front":
                frontLeft.setPower(speed);
                frontRight.setPower(speed);
                backLeft.setPower(speed);
                backRight.setPower(speed);
            case "back":
                frontLeft.setPower(-speed);
                frontRight.setPower(-speed);
                backLeft.setPower(-speed);
                backRight.setPower(-speed);
            case "left":
                frontLeft.setPower(-speed);
                frontRight.setPower(speed);
                backLeft.setPower(speed);
                backRight.setPower(-speed);
            case "right":
                frontLeft.setPower(speed);
                frontRight.setPower(-speed);
                backLeft.setPower(-speed);
                backRight.setPower(speed);
            default:
                RobotLog.d("Cannot move: bad direction");
        }
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);

    }
*/
    public void turn(double angle) {
        double current = odo.getHeading(AngleUnit.DEGREES);
        if (angle>current) {
            frontLeft.setPower(0.5);
            frontRight.setPower(-0.5);
            backLeft.setPower(0.5);
            backRight.setPower(-0.5);
            while ((angle-5)>current) {
                current = odo.getHeading(AngleUnit.DEGREES);
            }
            frontLeft.setPower(0);
            frontRight.setPower(0);
            backLeft.setPower(0);
            backRight.setPower(0);
        }
        else {
            frontLeft.setPower(-0.5);
            frontRight.setPower(0.5);
            backLeft.setPower(-0.5);
            backRight.setPower(0.5);
            while ((angle-5)<current) {
                current = odo.getHeading(AngleUnit.DEGREES);
            }

            frontLeft.setPower(0);
            frontRight.setPower(0);
            backLeft.setPower(0);
            backRight.setPower(0);
        }
    }
    public void movetocoord(float speed, Pose2D pos) {
        Pose2D cur = odo.getPosition();
        double xdes = pos.getX(DistanceUnit.MM);
        double ydes = pos.getY(DistanceUnit.MM);
        double xcur = cur.getX(DistanceUnit.MM);
        double ycur = cur.getY(DistanceUnit.MM);
        double xmove = xdes-xcur;
        double ymove = ydes-ycur;
        double head = (Math.atan2(ymove,xmove)*(180/Math.PI));

    }
    @Override
    public void runOpMode() {
        // Motor mapping
        frontLeft = hardwareMap.get(DcMotor.class, "fl");
        frontRight = hardwareMap.get(DcMotor.class, "fr");
        backLeft = hardwareMap.get(DcMotor.class, "bl");
        backRight = hardwareMap.get(DcMotor.class, "br");

        initodometry();

        telemetry.update();
        waitForStart();
        resetRuntime();

        if (opModeIsActive()) {
            turn(90);
        }
    }


}
