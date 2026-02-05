package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class BallTrackerV2 extends util {

    private boolean autoMode = false;
    private final ElapsedTime seatTimer = new ElapsedTime();
    private boolean selectorMoving = false;
    private final ElapsedTime selectorTimer = new ElapsedTime();
    private static final double SELECTOR_MOVE_TIME = 0.25; // tune this

    private static final double SEAT_CONFIRM_TIME = 0.12;


    public ArrayList<Integer> ballpos = new ArrayList<>(3);
    private int intakePosition = 0; // index of list for current voltage value
    private int outtakePosition = -1;
    private final Intake intake;
    private final BallColorDetection color;
    private final ElapsedTime elapsedTime;
    ArrayList<Double> intakePositions = new ArrayList<>();
    ArrayList<Double> outtakePositions = new ArrayList<>();

    public BallTrackerV2(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        color = new BallColorDetection(hardwareMap);
        selector.scaleRange(0, 1.0); // tune second value until its an optimal value for the servo
        for (int i = 0; i < 3; i++) {
            intakePositions.add(i, (i*0.38) % 1);
        }
        for (int i = 0; i < 3; i++) {
            outtakePositions.add(i, (0.16+(i*0.38))  % 1);
        }
        for (int i = 0; i < 3; i++) {
            ballpos.add(i, 0);
        }
        elapsedTime = new ElapsedTime();
        elapsedTime.reset();
    }

    public void turnToColor(int color) {
        if (ballpos.contains(color)) {
            outtakePosition = ballpos.indexOf(color);
            selector.setPosition(outtakePositions.get(outtakePosition));
        }
    }

    public boolean isFull() {
        return !ballpos.contains(0);
    }

    public int wherethefuckisthezero(){
        return ballpos.indexOf(0);
    }

    public int ballsRemaining() {
        int count = 0;
        for (int b : ballpos) {
            if (b != 0) count++;
        }
        return count;
    }

    public void setAutoMode(boolean enabled) {
        autoMode = enabled;
    }

    public void updateAutoIntake() {
        // Update selector movement state
        if (selectorMoving && selectorTimer.seconds() > SELECTOR_MOVE_TIME) {
            selectorMoving = false;
        }

        if (!autoMode) return;

        if (selectorMoving) {
            seatTimer.reset();
            return;
        }

        if (isFull()) {
            autoMode = false;  // stop automatic indexin
            // stop intake motor
            return;
        }

        int col = color.getColor(2);

        if (col != 0) { // ball detected
            if (seatTimer.seconds() > SEAT_CONFIRM_TIME) {
                intakeElement(intakePosition, col);
                turnToNextIntake();   // move selector to next slot
                seatTimer.reset();    // ready for next ball
            }
        } else {
            // no ball detected → do nothing
            seatTimer.reset(); // just reset the timer
        }
    }
    public int getOuttakePosition() {
        return outtakePosition;
    }




    public void turnToStartOuttake() {
        outtakePosition = 0;
        selector.setPosition(0.16);
    }
    public void turnToStartIntake() {
        intakePosition = 0;
        selector.setPosition(0);
    }

    public void turnToNextIntake() {
        selectorMoving = true;
        selectorTimer.reset();

        intakePosition = (intakePosition + 1) % 3;
        selector.setPosition(intakePositions.get(intakePosition));
        int placeholder = ballpos.get(2);
        ballpos.set(2, ballpos.get(1));
        ballpos.set(1, ballpos.get(0));
        ballpos.set(0, placeholder);
    }

    public void turnToNextOuttake() {
        selectorMoving = true;
        selectorTimer.reset();

        outtakePosition = (outtakePosition + 1) % 3;
        selector.setPosition(outtakePositions.get(outtakePosition));
    }

    public void intakeElement(int position, int element) {
        ballpos.set(position, element); // Sets intake slot to whatever color it is
    }

    public void outtakeElementPos(int position) {
        ballpos.set(position, 0); // Sets position to empty
    }

    public void outtakeElement(int element) {
        ballpos.set(ballpos.indexOf(element), 0); // sets the first appearance of given
        // element to empty
    }
/** legacy*/

    public void getBalls(LinearOpMode opMode, RobotFunctions r, int number) {
        final double timeout_Sec = 2.5;
        this.turnToStartIntake();
        int collected = 0;
        boolean found = false;
        tele.addData("IM HERE","yay");
        tele.update();
        intake.setFast();
        intake.startIntake(false);
        //r.startMotors(0.25);
        double startTime = elapsedTime.time(TimeUnit.MILLISECONDS);
        while ((collected <= number && opMode.opModeIsActive()) && (elapsedTime.time(TimeUnit.MILLISECONDS)-startTime) < (1000 * timeout_Sec)) {
            boolean col = color.ballExists(1);
            if (col) {
                //intakeElement(col);
                if (!found) {
                    //r.startMotors(0.1);
                    turnToNextIntake();
                    collected++;
                    found = true;
                }
            }
            if (! col && found && (
                    this.intakePositions.get(intakePosition)-0.03 < selector.getPosition() // in range, so it doesnt change found
            )  &&   this.intakePositions.get(intakePosition)+0.03 > selector.getPosition()) {
                found = false;
                //r.startMotors(0.3);
            }
            tele.addData("Remaining in millis:",(elapsedTime.time(TimeUnit.MILLISECONDS)-startTime));
            tele.addData("found?",found);
            tele.update();
        }
        r.stopMotors();
        //opMode.sleep(500);
    }
    /** REAL ONE */
    public void getBalls(LinearOpMode opMode, RobotFunctions r, int number, double timeout_Sec) {
        this.turnToStartIntake();
        int collected = 0;
        boolean found = false;
        tele.addData("IM HERE","yay");
        tele.update();
        intake.setFast();
        intake.startIntake(false);
        //r.startMotors(0.25);
        double startTime = elapsedTime.time(TimeUnit.MILLISECONDS);
        while ((collected < number && opMode.opModeIsActive()) && (elapsedTime.time(TimeUnit.MILLISECONDS)-startTime) < (1000 * timeout_Sec)) {
            boolean col = color.ballExists(2);
//            if (col) {
//                //intakeElement(col);
//                if (!found) {
//                    //r.startMotors(0.1);
//                    turnToNextIntake();
//                    collected++;
//                    found = true;
//                }
//            }
//            if (!col && found) {
//                found = false;
//                //r.startMotors(0.3);
//            }
            if (col) {
                if (collected!=2) {
                    turnToNextIntake();
                }
                opMode.sleep(350);
                collected++;
            }
            tele.addData("Remaining in millis:",(elapsedTime.time(TimeUnit.MILLISECONDS)-startTime));
            tele.addData("found?",found);
            tele.update();
        }
        opMode.sleep(100);
        r.stopMotors();
        intake.stopMotor();
    }
}