package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

/**
 * Standalone PIDF tuner for Shockwave's two directly coupled REV HD Hex motors.
 *
 * Hardware names must match the Robot Configuration:
 *   leftFlywheelMotor
 *   rightFlywheelMotor
 *
 * The two motors are mounted in opposite orientations, so this preserves the
 * signs used by the existing Flywheel class: left negative, right positive.
 */
@TeleOp(name = "Flywheel PIDF Tuner", group = "Tuning")
public class FlywheelPIDFTuner extends OpMode {

    private static final String LEFT_MOTOR_NAME = "leftFlywheelMotor";
    private static final String RIGHT_MOTOR_NAME = "rightFlywheelMotor";

    // Bare REV HD Hex motor: 28 ticks/rev (no gearbox reduction).
    private static final double TICKS_PER_REVOLUTION = 28.0;

    private static final double INITIAL_P = 4.200;
    private static final double INITIAL_F = 15.202;

    private static final double INITIAL_TARGET_RPM = 2800.0; // Sets initial target RPM to 2800 to match main TeleOp
    private static final double TARGET_RPM_STEP = 100.0;
    private static final double MAX_TARGET_RPM = 5500.0;

    private static final double P_STEP = 0.1;
    private static final double F_STEP = 0.1;
    private static final double MAX_P = 100.0;
    private static final double MAX_F = 50.0;

    private static final double STEADY_STATE_DELAY = 3.0; // Spin-up delay in seconds before steady-state calculation

    private DcMotorEx leftMotor;
    private DcMotorEx rightMotor;

    // Start with a proportional + feedforward (P + F) controller.
    private double p = INITIAL_P;
    private double f = INITIAL_F;
    private double targetRpm = INITIAL_TARGET_RPM;

    private boolean flywheelRunning = false;
    private boolean pidfSupported = true;
    private String pidfStatus = "Not applied";

    // Timing and averaging variables
    private boolean wasRunning = false;
    private double flywheelStartTime = 0.0;
    private double steadyStateStartTime = 0.0;
    private double lastLoopTime = 0.0;
    private double steadyStateRpmTime = 0.0;
    private double steadyStateDuration = 0.0;

    private double previousTargetRpm = INITIAL_TARGET_RPM;
    private double previousP = INITIAL_P;
    private double previousF = INITIAL_F;

    // Button edge detection prevents one press from changing a value every loop.
    private boolean xWasPressed;
    private boolean yWasPressed;
    private boolean aWasPressed;
    private boolean bWasPressed;
    private boolean upWasPressed;
    private boolean downWasPressed;
    private boolean leftWasPressed;
    private boolean rightWasPressed;

    @Override
    public void init() {
        leftMotor = hardwareMap.get(DcMotorEx.class, LEFT_MOTOR_NAME);
        rightMotor = hardwareMap.get(DcMotorEx.class, RIGHT_MOTOR_NAME);

        configureMotor(leftMotor);
        configureMotor(rightMotor);
        applyPIDF();

        wasRunning = false;
        flywheelStartTime = 0.0;
        steadyStateStartTime = 0.0;
        lastLoopTime = 0.0;
        steadyStateRpmTime = 0.0;
        steadyStateDuration = 0.0;
        previousTargetRpm = INITIAL_TARGET_RPM;
        previousP = INITIAL_P;
        previousF = INITIAL_F;

        telemetry.addLine("Flywheel PIDF tuner initialized.");
        telemetry.addLine("Press X to start/stop the flywheel.");
        telemetry.update();
    }

    private void configureMotor(DcMotorEx motor) {
        motor.setPower(0.0);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void loop() {
        boolean coefficientsChanged = false;

        // X toggles the flywheel on/off.
        if (gamepad1.x && !xWasPressed) {
            flywheelRunning = !flywheelRunning;
        }
        xWasPressed = gamepad1.x;

        // A/B decrease/increase F.
        if (gamepad1.a && !aWasPressed) {
            f = Math.max(0.0, f - F_STEP);
            coefficientsChanged = true;
        }
        aWasPressed = gamepad1.a;

        if (gamepad1.b && !bWasPressed) {
            f = Math.min(MAX_F, f + F_STEP);
            coefficientsChanged = true;
        }
        bWasPressed = gamepad1.b;

        // D-pad up/down increase/decrease P.
        if (gamepad1.dpad_up && !upWasPressed) {
            p = Math.min(MAX_P, p + P_STEP);
            coefficientsChanged = true;
        }
        upWasPressed = gamepad1.dpad_up;

        if (gamepad1.dpad_down && !downWasPressed) {
            p = Math.max(0.0, p - P_STEP);
            coefficientsChanged = true;
        }
        downWasPressed = gamepad1.dpad_down;

        // D-pad right/left increase/decrease the target RPM.
        if (gamepad1.dpad_right && !rightWasPressed) {
            targetRpm = Math.min(MAX_TARGET_RPM, targetRpm + TARGET_RPM_STEP);
        }
        rightWasPressed = gamepad1.dpad_right;

        if (gamepad1.dpad_left && !leftWasPressed) {
            targetRpm = Math.max(0.0, targetRpm - TARGET_RPM_STEP);
        }
        leftWasPressed = gamepad1.dpad_left;

        // Y restores the initial tuning values and immediately stops the motors.
        if (gamepad1.y && !yWasPressed) {
            flywheelRunning = false;
            leftMotor.setVelocity(0.0);
            rightMotor.setVelocity(0.0);
            p = INITIAL_P;
            f = INITIAL_F;
            targetRpm = INITIAL_TARGET_RPM;
            coefficientsChanged = true;
        }
        yWasPressed = gamepad1.y;

        if (coefficientsChanged) {
            applyPIDF();
        }

        double targetTicksPerSecond = targetRpm * TICKS_PER_REVOLUTION / 60.0;

        if (flywheelRunning) {
            // Preserve the directions from the existing Flywheel.setFlywheelSpeed().
            leftMotor.setVelocity(-targetTicksPerSecond);
            rightMotor.setVelocity(targetTicksPerSecond);
        } else {
            leftMotor.setVelocity(0.0);
            rightMotor.setVelocity(0.0);
        }

        // Use absolute values because the motors are mounted in opposite orientations.
        double leftTicksPerSecond = Math.abs(leftMotor.getVelocity());
        double rightTicksPerSecond = Math.abs(rightMotor.getVelocity());
        double leftRpm = leftTicksPerSecond * 60.0 / TICKS_PER_REVOLUTION;
        double rightRpm = rightTicksPerSecond * 60.0 / TICKS_PER_REVOLUTION;
        double avgRpm = (leftRpm + rightRpm) / 2.0;

        // Signed RPM errors (Target - Measured)
        double leftRpmError = targetRpm - leftRpm;
        double rightRpmError = targetRpm - rightRpm;

        // Track run time and steady-state RPM averages
        double currentTime = getRuntime();
        double runTime = 0.0;

        if (flywheelRunning) {
            // Reset steady-state delay if target RPM or PIDF coefficients change while running
            if (targetRpm != previousTargetRpm || p != previousP || f != previousF) {
                steadyStateStartTime = currentTime;
                steadyStateRpmTime = 0.0;
                steadyStateDuration = 0.0;
                previousTargetRpm = targetRpm;
                previousP = p;
                previousF = f;
            }

            if (!wasRunning) {
                flywheelStartTime = currentTime;
                steadyStateStartTime = currentTime;
                lastLoopTime = currentTime;
                steadyStateRpmTime = 0.0;
                steadyStateDuration = 0.0;
                previousTargetRpm = targetRpm;
                previousP = p;
                previousF = f;
                wasRunning = true;
            } else {
                double dt = currentTime - lastLoopTime;
                if (dt > 0) {
                    double prevTimeSinceChange = lastLoopTime - steadyStateStartTime;
                    double currTimeSinceChange = currentTime - steadyStateStartTime;

                    double effectiveDt = 0.0;
                    if (currTimeSinceChange > STEADY_STATE_DELAY) {
                        if (prevTimeSinceChange >= STEADY_STATE_DELAY) {
                            effectiveDt = dt;
                        } else {
                            effectiveDt = currTimeSinceChange - STEADY_STATE_DELAY;
                        }
                    }

                    if (effectiveDt > 0.0) {
                        steadyStateRpmTime += avgRpm * effectiveDt;
                        steadyStateDuration += effectiveDt;
                    }
                }
                lastLoopTime = currentTime;
            }
            runTime = currentTime - flywheelStartTime;
        } else {
            if (wasRunning) {
                wasRunning = false;
                steadyStateRpmTime = 0.0;
                steadyStateDuration = 0.0;
            }
        }

        double steadyStateAvgRpm = steadyStateDuration > 0 ? (steadyStateRpmTime / steadyStateDuration) : 0.0;

        telemetry.addData("State", flywheelRunning ? "RUNNING" : "STOPPED");
        telemetry.addData("Target", "%.0f RPM (%.1f ticks/s)", targetRpm, targetTicksPerSecond);
        telemetry.addData("Left motor measured", "%.0f RPM | %.1f ticks/s", leftRpm, leftTicksPerSecond);
        telemetry.addData("Right motor measured", "%.0f RPM | %.1f ticks/s", rightRpm, rightTicksPerSecond);
        telemetry.addData("Average measured RPM", "%.0f RPM", avgRpm);
        telemetry.addData("Left RPM error (Target - Measured)", "%.1f RPM", leftRpmError);
        telemetry.addData("Right RPM error (Target - Measured)", "%.1f RPM", rightRpmError);
        telemetry.addData("P", "%.4f (D-pad up/down)", p);
        telemetry.addData("I", "0.0000");
        telemetry.addData("D", "0.0000");
        telemetry.addData("F", "%.4f (A/B)", f);
        telemetry.addData("Final PIDF readout", "P=%.4f | I=0.0000 | D=0.0000 | F=%.4f", p, f);
        telemetry.addData("Flywheel Run Time", "%.2f s", runTime);
        telemetry.addData("Steady-State Avg RPM (Delay %.0fs)", "%.0f RPM", STEADY_STATE_DELAY, steadyStateAvgRpm);
        telemetry.addData("Steady-State Duration", "%.2f s", steadyStateDuration);
        telemetry.addData("PIDF status", pidfStatus);
        telemetry.addLine("X: start/stop | Y: reset | D-pad L/R: target RPM");
        telemetry.update();
    }

    private void applyPIDF() {
        if (!pidfSupported) {
            return;
        }

        PIDFCoefficients coefficients = new PIDFCoefficients(p, 0.0, 0.0, f);
        try {
            leftMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
            rightMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, coefficients);
            pidfStatus = "Applied to both motors";
        } catch (UnsupportedOperationException e) {
            pidfSupported = false;
            pidfStatus = "Not supported by current hub firmware";
        }
    }

    @Override
    public void stop() {
        if (leftMotor != null) {
            leftMotor.setVelocity(0.0);
        }
        if (rightMotor != null) {
            rightMotor.setVelocity(0.0);
        }
    }
}