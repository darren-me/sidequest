/*
/*
Copyright (c) 2024 Limelight Vision

All rights reserved.

Redistribution and use in source and binary forms, with or without modification,
are permitted (subject to the limitations in the disclaimer below) provided that
the following conditions are met:

Redistributions of source code must retain the above copyright notice, this list
of conditions and the following disclaimer.

Redistributions in binary form must reproduce the above copyright notice, this
list of conditions and the following disclaimer in the documentation and/or
other materials provided with the distribution.

Neither the name of FIRST nor the names of its contributors may be used to
endorse or promote products derived from this software without specific prior
written permission.

NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR
TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF
THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/
package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
/*
 * This OpMode illustrates how to use the Limelight3A Vision Sensor.
 *
 * see <a href="https://limelightvision.io/">Limelight</a>
 *
 * Notes on configuration:
 *
 *   The device presents itself, when plugged into a USB port on a Control Hub as an ethernet
 *   interface.  A DHCP server running on the Limelight automatically assigns the Control Hub an
 *   ip address for the new ethernet interface.
 *
 *   Since the Limelight is plugged into a USB port, it will be listed on the top level configuration
 *   activity along with the Control Hub Portal and other USB devices such as webcams.  Typically
 *   serial numbers are displayed below the device's names.  In the case of the Limelight device, the
 *   Control Hub's assigned ip address for that ethernet interface is used as the "serial number".
 *
 *   Tapping the Limelight's name, transitions to a new screen where the user can rename the Limelight
 *   and specify the Limelight's ip address.  Users should take care not to confuse the ip address of
 *   the Limelight itself, which can be configured through the Limelight settings page via a web browser,
 *   and the ip address the Limelight device assigned the Control Hub and which is displayed in small text
 *   below the name of the Limelight on the top level configuration screen.
 */

public class LimeLight {
    private Limelight3A limelight;
    private Telemetry telemetry;
    private Pose3D botpose;
    private double timeStamp;
    private double xPosition;
    private double yPosition;
    private double zPosition;
    private double heading;
    private double xOffset = 0;
    private double yOffset = 0;

    private SlidingAverage xAvg;
    private SlidingAverage yAvg;
    private SlidingAverage headingAvg;

    private double xPositionAvg;
    private double yPositionAvg;
    private double headingAvgVal;

    public LimeLight(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();

        xAvg = new SlidingAverage(5);
        yAvg = new SlidingAverage(5);
        headingAvg = new SlidingAverage(5);
    }

    public void update() {
        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            botpose = result.getBotpose();
            timeStamp = System.nanoTime() * 1e-9;

            double rawX = (botpose.getPosition().x * 100 / 2.54) + xOffset;
            double rawY = (botpose.getPosition().y * 100 / 2.54) + yOffset;
            double rawZ = (botpose.getPosition().z * 100 / 2.54);
            double rawHeading = Math.toRadians(botpose.getOrientation().getYaw());

            xPosition = rawX;
            yPosition = rawY;
            zPosition = rawZ;
            heading = rawHeading;

            xPositionAvg = xAvg.update(rawX);
            yPositionAvg = yAvg.update(rawY);
            headingAvgVal = headingAvg.update(rawHeading);

            telemetry.addData("LL Valid", true);
            telemetry.addData("Average X: ", xPositionAvg);
            telemetry.addData("Average Y: ", yPositionAvg);
            telemetry.addData("Heading Avg (deg)", Math.toDegrees(headingAvgVal));
        } else {
            xPosition = yPosition = zPosition = heading = Double.NaN;
            xPositionAvg = yPositionAvg = headingAvgVal = Double.NaN;

            xAvg.reset();
            yAvg.reset();
            headingAvg.reset();

            telemetry.addData("LL Valid", false);
        }
        telemetry.update();
    }
    public double getDistance() {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return Double.NaN;
        }

        double ty = result.getTy();

        double cameraHeight = 16.0;
        double targetHeight = 30.0;
        double cameraPitch = 0.0;

        double angle = Math.toRadians(cameraPitch + ty);
        return (targetHeight - cameraHeight) / Math.tan(angle);
    }
    public boolean hasValidPose() {
        return !Double.isNaN(xPosition);
    }
    public void setOffsets(double xOffset, double yOffset) {
        this.xOffset = xOffset;
        this.yOffset = yOffset;
    }
}
