package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;

// Ball position tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTracker extends util {
    public static ArrayList<Integer> ballpos = new ArrayList<>();
    public static String alignment = "intake";

    public BallTracker(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
    }
// The alignment will be different, since intake/outtake cannot both have a ball at the same time.
// The balls are tracked clockwise, with the point of alignment as first index in the ArrayList.
// Index 0 will always be whatever the thing is aligned to.

    public void setAlignment(String align) {
        if ((align.equals("intake") || align.equals("outtake"))) {
            if (align.equals(BallTracker.alignment)) {
                alignment = align;
                servoRotate(selector, selectorInfo, 60, 0.7);
                int first = ballpos.remove(0);
                ballpos.add(2, first);
            } else {
                tele.addData("Note:","already at alignment");
                tele.update();
            }
        } else {
            tele.addData("Bad Direction:","impossible alignment");
            tele.update();
        }
    }

    public void swapAlignment() {
        if (alignment.equals("intake")) {
            setAlignment("outtake");
        } else {
            setAlignment("intake");
        }
    }

// Turn right is clockwise turn; left is counterclockwise. Think of it looking at the turning
// mechanism from above.

    public void turnRight() { // move all values one unit to the right by placing last element in first
        int last = ballpos.remove(2);
        ballpos.add(0,last);
        servoRotate(selector, selectorInfo, 120,0.7);
        // sorter can rotate in proper directions
    }

    public void turnLeft() { // reverse of turnright
        int first = ballpos.remove(0);
        ballpos.add(2,first);
        servoRotate(selector, selectorInfo, -120,0.7);
    }

    public void turnToEmpty() {
        if (ballpos.get(1) == 0) {
            turnLeft();
        } else if (ballpos.get(2) == 0) {
            turnRight();
        } else {
            assert true;
        }
    }

    public void intakeElement(int element) {
        ballpos.add(0,element); // Sets intake slot to whatever color it is
    }

    public void outtakeElement() {
        ballpos.set(0,0); // Sets outtake slot to empty
    }

    public void initServoAnalog(CRServo servo, AnalogInput ai) {
        // VERY important servo function, since axon servos do not start tracking voltage until  it moves
        servoRotate(servo,ai,5,0.5);
        servoRotate(servo,ai,-5,0.5);
    }

    public void servoRotate(CRServo servo, AnalogInput ai, double angle, double speed) {
        if (angle < 360 && angle > -360) {
            DcMotorSimple.Direction direction;
            if (Math.signum(angle) == -1) {
                direction = DcMotorSimple.Direction.FORWARD;
            } else {
                direction = DcMotorSimple.Direction.REVERSE;
            }
            servo.setDirection(direction);
            servo.setPower(speed); // Start servo movement
            double startVoltage = ai.getVoltage();
            double targetVoltage =
                    ((startVoltage + ((angle / 360) * 3.3)) % 3.3
                    );
            double currentVoltage = startVoltage;
            tele.addData("Voltage:", currentVoltage);
            tele.addData("Target voltage:", targetVoltage);
            tele.update();
            while (!(targetVoltage - 0.05 < currentVoltage && currentVoltage < targetVoltage + 0.05)) {
                currentVoltage = ai.getVoltage();
                tele.addData("Voltage:", currentVoltage);
                tele.addData("Target voltage:", targetVoltage);
                tele.update();
            }
            servo.setPower(0);
        } else {
            int halfRotations = Math.toIntExact(Math.floorDiv( // idk why floor div can't take an int
                    Math.round(angle),
                    180)); // half rotations to safely rotate how much needed
            double extra = angle % (halfRotations*180); // how much extra to get to desired angle after half rotations
            for (int i=0; i<halfRotations; i++) { // recursive function!!
                servoRotate(servo,ai,180,speed); // turn 180 for how many half rotations there are
            }
            servoRotate(servo,ai,extra,speed); // finish the last bit of turn
        }
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
