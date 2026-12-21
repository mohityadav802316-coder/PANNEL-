#pragma once

#include <mutex>
#include <string>

namespace vgl {

enum class EngineState {
    UNINITIALIZED,
    STANDBY,
    ACTIVE_CONTACT_MODE,
    ERROR
};

/**
 * Tracks strictly local application state transitions for the demo engine.
 */
class StateManager {
public:
    StateManager();

    EngineState getState() const;
    std::string getStateLabel() const;
    void setState(EngineState newState);
    void recordActivationAttempt(bool granted);
    int getActivationCount() const;
    int getBlockedCount() const;
    long long getInitializedAtMs() const;
    void markInitialized();
    void reset();

private:
    static long long nowMs();

    mutable std::mutex mutex_;
    EngineState state_;
    int activationCount_;
    int blockedCount_;
    long long initializedAtMs_;
};

} // namespace vgl
