package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.robot.Robot;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
// Ball intakePosition tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTrackerV2 extends util {
    public ArrayList<Integer> ballpos = new ArrayList<>(3);
    private int intakePosition = 0; // index of list for current voltage value
    private int outtakePosition = 0;
    private final Intake intake;
    private final BallColorDetection color;
    ArrayList<Double> intakePositions = new ArrayList<>();
    ArrayList<Double> outtakePositions = new ArrayList<>();

    private boolean ready = false;
    private double targetOuttakePos;
    private final double tolerance = 0.01; // 1% of servo range



    public BallTrackerV2(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        color = new BallColorDetection(hardwareMap);
        //selector.scaleRange(0, 1.0); // tune second value until its an optimal value for the servo
        for (int i = 0; i < 3; i++) {
            intakePositions.add(i, (i*0.38));
        }
        for (int i = 0; i < 3; i++) {
            outtakePositions.add(i, 0.16+(i*0.38));
        }

        for (int i = 0; i < 3; i++) {
            ballpos.add(i, 0);
        }
    }

    public void turnToEmpty() {
        turnToColor(0);
    }

    public void turnToColor(int color) {
        if (ballpos.contains(color)) {
            outtakePosition = ballpos.indexOf(color);
            selector.setPosition(outtakePositions.get(outtakePosition));
        }
    }

    public void turnToNextIntake() {
        intakePosition = (intakePosition + 1) % 3;
        selector.setPosition(intakePositions.get(intakePosition));
    }


    public void turnToNextOuttake() {


        if (outtakePosition == 2) {
            selector.setPosition(1.3); // force full forward rotation (360°)
            outtakePosition = 0;
        } else {
            outtakePosition++;
        }
        selector.setPosition(outtakePositions.get(outtakePosition));

        ready = true;

    }



    public void intakeElement(int position, int element) {
        ballpos.set(position, element); // Sets intake slot to whatever color it is
    }
    public boolean isReady() {
        return ready;
    }

    public void outtakeElementPos(int position) {
        ballpos.set(position, 0); // Sets position to empty
    }

    public void outtakeElement(int element) {
        ballpos.set(ballpos.indexOf(element), 0); // sets the first appearance of given
        // element to empty
    }

    public void getBalls(LinearOpMode opMode, RobotFunctions r, int number) {
        selector.setPosition(0);
        int collected = 0;
        boolean found = false;
        tele.addData("IM HERE","yay");
        tele.update();
        intake.setFast();
        intake.startIntake(false);
        r.startMotors(0.3);
        while (collected <= number && opMode.opModeIsActive()) {
            int col = color.getColor(2);
            if (col != 0) {
                //intakeElement(col);
                if (!found) {
                    r.startMotors(0.1);
                    turnToNextIntake();
                    collected++;
                    found = true;
                }
            }
            if (col == 0 && found) {
                found = false;
                r.startMotors(0.3);
            }
        }
        r.stopMotors();
    }
}