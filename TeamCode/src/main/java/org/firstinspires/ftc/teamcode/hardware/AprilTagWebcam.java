package org.firstinspires.ftc.teamcode.hardware;

import org.firstinspires.ftc.vision.VisionPortalImpl;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.ArrayList;
import java.util.List;

public class AprilTagWebcam {

    private AprilTagProcessor aprilTagProcessor;
    private VisionPortalImpl visionPortal;
    private List<AprilTagDetection> detectedTags = new ArrayList<>();
}

// Keep watching https://www.youtube.com/watch?v=OZt33z-lyYo&list=PLRHdgFNRLyaPiZ5rvINwMmGMHEIL9usla&index=26
// starting at 5:00