package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.hardware.Blocker;
import org.firstinspires.ftc.teamcode.hardware.FlywheelPID;
import org.firstinspires.ftc.teamcode.hardware.Intake;
import org.firstinspires.ftc.teamcode.hardware.MecanumDrivetrain;
import org.firstinspires.ftc.teamcode.hardware.ServoGates;
import org.firstinspires.ftc.teamcode.hardware.SimpleMecanumDrivetrain;

@TeleOp(name="Shockwave PID")
public class ShockwaveMecanumPID extends OpMode {

    MecanumDrivetrain drivetrain = new MecanumDrivetrain();
    FlywheelPID flywheel = new FlywheelPID();
    Intake intake = new Intake();
    ServoGates servoGates = new ServoGates();
    Blocker blocker = new Blocker();
    private static final double intakeMaxPower = 1.0;
    double targetRPM = 2800.0;
    double targetRPMOG = 2800.0;
    double forward, strafe, rotate;
    private boolean dpadWasPressed = false;
    private boolean blockerIsUp = false;
    private boolean continuousFlywheel = false;
    private boolean flywheelToggleWasPressed = false;
    private boolean wasFlywheelRunning = false; // Tracks flywheel state changes for timer reset
    private double flywheelStartTime = 0.0; // Telemetry timer start time in seconds
    private double totalRpmTime = 0.0; // Accumulated RPM-time product for overall time average
    private double totalRunTime = 0.0; // Accumulated active flywheel run time in seconds
    private double lastLoopTime = 0.0; // Timestamp of previous loop iteration in seconds

    private static final double STEADY_STATE_DELAY = 3.0; // Spin-up delay in seconds before recording steady state
    private double steadyStateStartTime = 0.0; // Timestamp when current steady-state baseline started
    private double steadyStateRpmTime = 0.0; // Accumulated RPM-time product after spin-up delay
    private double steadyStateDuration = 0.0; // Duration of steady state measurement in seconds
    private double previousTargetRPM = 2800.0; // Tracks target RPM changes to reset steady-state delay

    @Override
    public void init() {
        drivetrain.init(hardwareMap);
        flywheel.init(hardwareMap);
        intake.init(hardwareMap);
        servoGates.init(hardwareMap);
        blocker.init(hardwareMap);
        blocker.blockerDown();
        wasFlywheelRunning = false;
        flywheelStartTime = 0.0;
        steadyStateStartTime = 0.0;
        totalRpmTime = 0.0;
        totalRunTime = 0.0;
        steadyStateRpmTime = 0.0;
        steadyStateDuration = 0.0;
        lastLoopTime = 0.0;
        previousTargetRPM = targetRPM;
    }

    @Override
    public void loop() {

        // Mecanum drivetrain
        // Uses absolute values > 0.1 to prevent stick drift
        if (Math.abs(gamepad1.left_stick_y) > 0.1) {
            forward = -gamepad1.left_stick_y;
        }
        else{
            forward = 0;
        }
        if (Math.abs(gamepad1.left_stick_x) > 0.1) {
            strafe = gamepad1.left_stick_x;
        }
        else{
            strafe = 0;
        }
        if (Math.abs(gamepad1.right_stick_x) > 0.1) {
            rotate = gamepad1.right_stick_x;
        }
        else{
            rotate = 0;
        }
        // Dpad controls for mecanum
        if (gamepad1.dpad_up) {
            forward = 1;
        }
        if (gamepad1.dpad_left) {
            strafe = -1;
        }
        if (gamepad1.dpad_right) {
            strafe = 1;
        }
        if (gamepad1.dpad_down) {
            forward = -1;
        }
        drivetrain.drive(forward, strafe, rotate); // Use .driveFieldRelative for field relative or .drive for robot relative
        if (gamepad1.touchpadWasPressed()) {
            drivetrain.resetIMU(); // Reset the IMU to ensure accurate field-relative driving
        }

        // Intake
        if (gamepad2.right_trigger_pressed) {
            intake.setIntakeMotor(intakeMaxPower); // Set intake power
        }
        else if (gamepad2.right_bumper) {
            intake.setIntakeMotor(-0.35 * intakeMaxPower); // Allow intake to push ball back out
        }
        else {
            intake.setIntakeMotor(0);
        }

        // Flywheel

        if (gamepad2.circleWasPressed()) {
            continuousFlywheel = !continuousFlywheel;
        }

        double currentTime = getRuntime(); // Gets elapsed OpMode runtime in seconds

        if (continuousFlywheel) {
            flywheel.setTargetRPM(targetRPM); // Sets target RPM velocity control
            if (!wasFlywheelRunning) { // Flywheel just started running
                flywheelStartTime = currentTime; // Records start timestamp
                steadyStateStartTime = currentTime; // Records steady-state baseline start timestamp
                lastLoopTime = currentTime; // Sets initial loop timestamp
                totalRpmTime = 0.0; // Resets time average sum
                totalRunTime = 0.0; // Resets run time accumulator
                steadyStateRpmTime = 0.0; // Resets steady-state RPM sum
                steadyStateDuration = 0.0; // Resets steady-state duration
                previousTargetRPM = targetRPM; // Synchronizes target tracker
                wasFlywheelRunning = true; // Sets running state flag
            } else {
                // If target RPM changed during operation, reset steady-state averaging & restart delay
                if (targetRPM != previousTargetRPM) {
                    steadyStateStartTime = currentTime;
                    steadyStateRpmTime = 0.0;
                    steadyStateDuration = 0.0;
                    previousTargetRPM = targetRPM;
                }

                double dt = currentTime - lastLoopTime; // Calculates delta time between loop iterations
                if (dt > 0) { // Ensures valid positive time step
                    double currentAvg = flywheel.getAverageRPM();
                    totalRpmTime += currentAvg * dt; // Accumulates overall integrated RPM over time
                    totalRunTime += dt; // Accumulates total running time in seconds

                    // Exact boundary calculation: only portion of dt occurring after STEADY_STATE_DELAY
                    double prevTimeSinceTarget = lastLoopTime - steadyStateStartTime;
                    double currTimeSinceTarget = currentTime - steadyStateStartTime;

                    double effectiveDt = 0.0;
                    if (currTimeSinceTarget > STEADY_STATE_DELAY) {
                        if (prevTimeSinceTarget >= STEADY_STATE_DELAY) {
                            effectiveDt = dt;
                        } else {
                            effectiveDt = currTimeSinceTarget - STEADY_STATE_DELAY;
                        }
                    }

                    if (effectiveDt > 0.0) {
                        steadyStateRpmTime += currentAvg * effectiveDt;
                        steadyStateDuration += effectiveDt;
                    }
                }
                lastLoopTime = currentTime; // Updates last loop timestamp
            }
        }
        else {
            flywheel.stopFlywheel(); // Stops flywheel motors
            if (wasFlywheelRunning) { // Flywheel just stopped running
                totalRpmTime = 0.0; // Resets time average sum on stop
                totalRunTime = 0.0; // Resets run time accumulator on stop
                steadyStateRpmTime = 0.0; // Resets steady-state RPM sum
                steadyStateDuration = 0.0; // Resets steady-state duration
                wasFlywheelRunning = false; // Resets running state flag
            }
        }
        // Adjust target RPM on the fly using D-pad
        if (!dpadWasPressed) {
            if (gamepad2.dpad_up) {
                targetRPM += 100.0; // Increases target RPM by 100
                dpadWasPressed = true;
            }
            else if (gamepad2.dpad_down) {
                targetRPM -= 100.0; // Decreases target RPM by 100
                dpadWasPressed = true;
            }
            else if (gamepad2.dpad_left || gamepad2.dpad_right) {
                targetRPM = targetRPMOG; // Resets target RPM to default
            }
        }
        if (!gamepad2.dpad_up && !gamepad2.dpad_down) {
            dpadWasPressed = false;
        }
        // Clamp target RPM between 0 and 6000
        if (targetRPM > 6000.0) {
            targetRPM = 6000.0;
        }
        if (targetRPM < 0.0) {
            targetRPM = 0.0;
        }
        // Print velocity metrics and error
        double leftRpm = flywheel.getLeftMotorRPM();
        double rightRpm = flywheel.getRightMotorRPM();
        double currentAvgRpm = flywheel.getAverageRPM();
        double rpmError = targetRPM - currentAvgRpm; // Signed error: Target - Measured
        double elapsedRunningTime = continuousFlywheel ? (currentTime - flywheelStartTime) : 0.0;
        double timeAvgRpm = totalRunTime > 0 ? (totalRpmTime / totalRunTime) : 0.0;
        double steadyStateAvgRpm = steadyStateDuration > 0 ? (steadyStateRpmTime / steadyStateDuration) : 0.0;

        telemetry.addData("Target RPM", targetRPM);
        telemetry.addData("Left Motor RPM", leftRpm);
        telemetry.addData("Right Motor RPM", rightRpm);
        telemetry.addData("Current Avg RPM", currentAvgRpm);
        telemetry.addData("RPM Error (Target - Avg)", rpmError);
        telemetry.addData("Time Avg RPM (Overall)", timeAvgRpm);
        telemetry.addData("Steady-State Avg RPM", steadyStateAvgRpm);
        telemetry.addData("Steady-State Duration (s)", steadyStateDuration);
        telemetry.addData("Flywheel Run Time (s)", elapsedRunningTime);

        // Servo Gates
        if (gamepad2.cross) {
            servoGates.openNectarServo();
        }
        else {
            servoGates.closeNectarServo();
        }

        // Blocker
        // blockerIsUp boolean code
        if (gamepad2.touchpadWasPressed()) { // Switch the state of blockerIsUp
            blockerIsUp = !blockerIsUp;
        }
        // Move the blocker
        if (blockerIsUp) {
            blocker.blockerUp();
        }
        else {
            blocker.blockerDown();
        }
    }

    @Override
    public void stop() {
        flywheel.stopFlywheel();
    }

}