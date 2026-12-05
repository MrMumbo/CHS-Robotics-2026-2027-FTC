package org.firstinspires.ftc.teamcode.Libraries.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class LimeLight {

    /* Useful methods:
       getTargetPoseRobotSpace()
       getRobotPoseFieldSpace()
       boolean uploaded = uploadFieldmap(fieldMap, null)
     */

    // ----- tuning -----
    // The hive must look "flipped" for this long, without interruption, before we believe it.
    private static final double TIP_CONFIRM_SECONDS = 0.4;
    // Another tag has to be this much FARTHER (10%) than the current prime tag before we switch to it.
    private static final double SWITCH_MARGIN = 0.10;
    // A hive side counts as "up" when its measured height is above this.
    private static final double TIP_HEIGHT_THRESHOLD = 130;

    public Limelight3A limelight3A;

    private LLResult result;

    public double side1 = 0;
    public double side2 = 0;

    public boolean currentTip = false;

    public int primeID = 0;

    public boolean alliance = false;

    public int llHeight = 0;

    public int llDegrees = 0;

    private final ElapsedTime tipTimer = new ElapsedTime();
    private boolean tipDisagreeing = false;

    public void initLL(HardwareMap hwMap)
    {
        limelight3A = hwMap.get(Limelight3A.class, "limelight");
        limelight3A.pipelineSwitch(0);
    }

    public void defineLLConstants(int height, int degrees)
    {
        llHeight = height;
        llDegrees = degrees;
    }

    public void updateAlliance(boolean gamepadControl)
    {
        if (gamepadControl)
        {
            alliance = !alliance;
        }
    }

    public void printAlliance(Telemetry telemetry)
    {
        if (alliance)
        {
            telemetry.addLine("Alliance Blue");
            telemetry.addLine("");
        }
        else
        {
            telemetry.addLine("Alliance Red");
            telemetry.addLine("");
        }
    }

    public void updateVision()
    {
        result = limelight3A.getLatestResult();
        updateHiveHeights(alliance);
    }

    public LLResult getTagValues(int ID)
    {
        if (result != null && result.isValid())
        {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults())
            {
                if (tag.getFiducialId() == ID)
                {
                    if (LLActive(tag.getFiducialId()))
                    {
                        return result;
                    }
                }
            }
        }

        return null;
    }

    // Returns the data for ONE specific tag (its own tx, ty, pose). Use this instead of
    // getTagValues, which returns the whole result (the Limelight's overall "primary" target).
    public LLResultTypes.FiducialResult getTag(int id) {
        if (result != null && result.isValid()) {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                if (tag.getFiducialId() == id) return tag;
            }
        }
        return null;
    }

    public void printTagIds(Telemetry telemetry)
    {
        if (result != null && result.isValid())
        {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults())
            {
                telemetry.addData("LLID: ", tag.getFiducialId());
            }
        }
        else
        {
            telemetry.addLine("Limelight Failed to fetch data");
        }
    }

    public double getAprilTagPoseY(int ID)
    {
        if (result != null && result.isValid()) {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {

                int id = tag.getFiducialId();

                Pose3D tagPose = tag.getTargetPoseRobotSpace();

                double y = tagPose.getPosition().y;

                if (id == ID)
                {
                    return y;
                }
            }
        }
        return 0;
    }

    public boolean LLActive()
    {
        if (result != null && result.isValid())
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    public boolean LLActive(int id)
    {
        if (result != null && result.isValid()) {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {

                if (tag.getFiducialId() == id && tag != null)
                {
                    return true;
                }
            }
        }
        return false;
    }

    // The four tag IDs on the hive side we care about, for this alliance and this flip state.
    private int[] getAllianceTagIds(boolean alliance, boolean currentFlip)
    {
        if (alliance)
        {
            return currentFlip ? new int[]{42, 43, 44, 45} : new int[]{38, 39, 40, 41};
        }
        return currentFlip ? new int[]{34, 35, 36, 37} : new int[]{30, 31, 32, 33};
    }

    private static boolean contains(int[] ids, int id)
    {
        for (int x : ids)
        {
            if (x == id) return true;
        }
        return false;
    }

    // Straight-line distance from the robot to a tag (any units, as long as all three axes
    // match, which they do). Only used to compare tags against each other.
    private double distanceTo(LLResultTypes.FiducialResult tag)
    {
        Pose3D pose = tag.getTargetPoseRobotSpace();
        if (pose == null) return 0;
        double x = pose.getPosition().x;
        double y = pose.getPosition().y;
        double z = pose.getPosition().z;
        return Math.sqrt(x * x + y * y + z * z);
    }

    // Picks the prime tag (the one we aim at and measure range from): the FARTHEST visible tag
    // on the alliance hive side we're looking at. Only that alliance's four tags are considered,
    // so the other hive's tags can never be picked. The current prime tag is kept unless another
    // tag is clearly farther (SWITCH_MARGIN), so it doesn't flip back and forth when two tags are
    // about the same distance. Call every loop while tracking.
    public int grabTagValueAlliance(boolean alliance, boolean currentFlip)
    {
        int[] tagIds = getAllianceTagIds(alliance, currentFlip);

        int farthestId = 0;
        double farthestDist = -1;
        double primeDist = -1; // stays -1 if the current prime tag isn't visible or isn't in this set

        if (result != null && result.isValid())
        {
            for (LLResultTypes.FiducialResult tag : result.getFiducialResults())
            {
                int id = tag.getFiducialId();
                if (!contains(tagIds, id)) continue;

                double dist = distanceTo(tag);
                if (dist > farthestDist)
                {
                    farthestDist = dist;
                    farthestId = id;
                }
                if (id == primeID)
                {
                    primeDist = dist;
                }
            }
        }

        if (farthestId == 0)
        {
            primeID = 0;                    // none of this hive's tags are visible
        }
        else if (primeDist < 0)
        {
            primeID = farthestId;           // no valid prime yet (or it dropped out): take the farthest
        }
        else if (farthestDist > primeDist * (1 + SWITCH_MARGIN))
        {
            primeID = farthestId;           // something is clearly farther than our prime tag
        }
        // otherwise keep the current prime tag

        return primeID;
    }

    // Distance-like number from the prime tag's angle and height. This is the formula you tuned;
    // it is NOT in real inches (pose Y is in meters, llHeight is in inches), so if you move
    // the camera you will need to retune the numbers in updateVelocity.
    public double getRange(int id) {
        LLResultTypes.FiducialResult tag = getTag(id);
        if (tag == null) return 0;
        double angle = Math.toRadians(llDegrees + tag.getTargetYDegrees());
        return Math.abs((getAprilTagPoseY(id) - llHeight) / Math.tan(angle));
    }

    public double updateVelocity(int id) {
        if (getTag(id) == null) return 1080;
        double v = 1080 + (20 - getRange(id)) * 5;
        if (Double.isNaN(v) || Double.isInfinite(v)) return 1080; // tan() hit zero: use the default
        return v;
    }

    public double compareAndGrabHeights(int height)
    {
        double tempHeight = Double.NEGATIVE_INFINITY;
        boolean foundTag = false;
        int[] tagsToCheck = new int[0];
        if (height == 1 || height == 2)
        {
            int[] Tags1 = {34, 35, 36, 37};
            int[] Tags2 = {30, 31, 32, 33};
            tagsToCheck = (height == 1) ? Tags1 : Tags2;
        }
        else
        {
            int[] Tags1 = {42, 43, 44, 45};
            int[] Tags2 = {38, 39, 40, 41};
            tagsToCheck = (height == 3) ? Tags1 : Tags2;
        }

        for (int tagId : tagsToCheck) {
            LLResult res = getTagValues(tagId);
            if (res != null && res.isValid()) {
                double y = getAprilTagPoseY(tagId);
                if (!foundTag || tempHeight < y) {
                    tempHeight = y;
                    foundTag = true;
                }
            }
        }
        return foundTag ? (Math.abs(tempHeight) * 100) : 0;
    }

    public void resetHiveHeights()
    {
        side1 = 0;
        side2 = 0;
        tipDisagreeing = false;
    }

    public void updateHiveHeights(boolean alliance)
    {
        // 151 is Up
        if (alliance)
        {
            side1 = compareAndGrabHeights(3);
            side2 = compareAndGrabHeights(4);
        }
        else
        {
            side1 = compareAndGrabHeights(1);
            side2 = compareAndGrabHeights(2);
        }

        if (side1 > TIP_HEIGHT_THRESHOLD || side2 > TIP_HEIGHT_THRESHOLD)
        {
            boolean seenTip = (side1 >= side2);

            if (seenTip == currentTip)
            {
                tipDisagreeing = false;
            }
            else if (!tipDisagreeing)
            {
                tipDisagreeing = true;
                tipTimer.reset();
            }
            else if (tipTimer.seconds() > TIP_CONFIRM_SECONDS)
            {
                currentTip = seenTip;
                tipDisagreeing = false;
                primeID = 0;
            }
        }
    }

    public void grabHiveHeightDiagnostics(Telemetry telemetry)
    {
        if (!currentTip)
        {
            telemetry.addLine("Facing us is up");
        }
        else
        {
            telemetry.addLine("Facing us is down");
        }

        telemetry.addData("Back Tip: ", side1);
        telemetry.addData("Front Tip: ", side2);
        telemetry.addLine("");
        //if current tip true facing us if up is false facing us is down
    }
    public void resetPrimeID()
    {
        primeID = 0;
    }

    public void startCamera()
    {
        limelight3A.start();
    }

    public void stopCamera()
    {
        limelight3A.stop();
    }

    public void printStatus(Telemetry telemetry)
    {
        if (limelight3A != null) {
            LLStatus status = limelight3A.getStatus();
            telemetry.addData("LL Connected", limelight3A.isConnected());
            telemetry.addData("LL FPS", status != null ? status.getFps() : 0);
            telemetry.addData("LL Valid Result", result != null && result.isValid());
        } else {
            telemetry.addData("Limelight", "Not Initialized");
        }
    }
}