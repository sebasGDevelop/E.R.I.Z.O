package dev.erizo.firewall.missions;

import dev.erizo.firewall.defense.DefenseMatch;
import dev.erizo.firewall.defense.MatchCommand;

/** The player's answer to a spy mission at a tick; replaying it re-checks the answer and its reward. */
public record AnswerMissionCommand(int tick, Mission mission, int chosenOption) implements MatchCommand {

    @Override
    public void applyTo(DefenseMatch match) {
        MissionResult result = mission.evaluate(chosenOption);
        match.applyMissionReward(result.missionId(), result.success(), result.bitsReward());
    }
}
