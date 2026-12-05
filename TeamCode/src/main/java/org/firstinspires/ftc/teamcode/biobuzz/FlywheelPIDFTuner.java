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

    // Bare REV HD Hex motor: no gearbox reduction.
    private static final double TICKS_PER_REVOLUTION = 28.0;
    private static final double NOMINAL_MAX_RPM = 6000.0;
    private static final double NOMINAL_MAX_TICKS_PER_SECOND =
            NOMINAL_MAX_RPM * TICKS_PER_REVOLUTION / 60.0;

    // Approximate feedforward starting point: 32767 / nominal max ticks/sec.
    // This is only a starting estimate; tune F on the actual robot.
    private static final double INITIAL_F = 32767.0 / NOMINAL_MAX_TICKS_PER_SECOND;

    private static final double INITIAL_TARGET_RPM = 3000.0;
    private static final double TARGET_RPM_STEP = 100.0;
    private static final double MAX_TARGET_RPM = 5500.0;

    private static final double P_STEP = 0.1;
    private static final double F_STEP = 0.1;
    private static final double MAX_P = 100.0;
    private static final double MAX_F = 50.0;

    private DcMotorEx leftMotor;
    private DcMotorEx rightMotor;

    // Start with a feedforward-only controller, as in the video.
    private double p = 0.0;
    private double f = INITIAL_F;
    private double targetRpm = INITIAL_TARGET_RPM;

    private boolean flywheelRunning = false;
    private boolean pidfSupported = true;
    private String pidfStatus = "Not applied";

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

        // Y restores the initial tuning values and stops the motors.
        if (gamepad1.y && !yWasPressed) {
            flywheelRunning = false;
            p = 0.0;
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

        telemetry.addData("State", flywheelRunning ? "RUNNING" : "STOPPED");
        telemetry.addData("Target", "%.0f RPM (%.1f ticks/s)", targetRpm, targetTicksPerSecond);
        telemetry.addData("Left motor", "%.0f RPM | %.1f ticks/s", leftRpm, leftTicksPerSecond);
        telemetry.addData("Right motor", "%.0f RPM | %.1f ticks/s", rightRpm, rightTicksPerSecond);
        telemetry.addData("Left error", "%.1f ticks/s", targetTicksPerSecond - leftTicksPerSecond);
        telemetry.addData("Right error", "%.1f ticks/s", targetTicksPerSecond - rightTicksPerSecond);
        telemetry.addData("P", "%.3f (D-pad up/down)", p);
        telemetry.addData("I", "0.000 (not used)");
        telemetry.addData("D", "0.000 (not used)");
        telemetry.addData("F", "%.3f (A/B)", f);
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
            leftMotor.setPower(0.0);
        }
        if (rightMotor != null) {
            rightMotor.setPower(0.0);
        }
    }
}