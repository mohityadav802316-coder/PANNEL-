#include "state_manager.hpp"

#include <chrono>

namespace vgl {

StateManager::StateManager()
    : state_(EngineState::UNINITIALIZED),
      activationCount_(0),
      blockedCount_(0),
      initializedAtMs_(0) {}

long long StateManager::nowMs() {
    using namespace std::chrono;
    return duration_cast<milliseconds>(system_clock::now().time_since_epoch()).count();
}

EngineState StateManager::getState() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return state_;
}

std::string StateManager::getStateLabel() const {
    std::lock_guard<std::mutex> lock(mutex_);
    switch (state_) {
        case EngineState::UNINITIALIZED: return "UNINITIALIZED";
        case EngineState::STANDBY: return "STANDBY";
        case EngineState::ACTIVE_CONTACT_MODE: return "ACTIVE_DEMO";
        case EngineState::ERROR: return "ERROR";
    }
    return "UNKNOWN";
}

void StateManager::setState(EngineState newState) {
    std::lock_guard<std::mutex> lock(mutex_);
    state_ = newState;
}

void StateManager::recordActivationAttempt(bool granted) {
    std::lock_guard<std::mutex> lock(mutex_);
    if (granted) {
        activationCount_++;
        state_ = EngineState::ACTIVE_CONTACT_MODE;
    } else {
        blockedCount_++;
        state_ = EngineState::STANDBY;
    }
}

int StateManager::getActivationCount() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return activationCount_;
}

int StateManager::getBlockedCount() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return blockedCount_;
}

long long StateManager::getInitializedAtMs() const {
    std::lock_guard<std::mutex> lock(mutex_);
    return initializedAtMs_;
}

void StateManager::markInitialized() {
    std::lock_guard<std::mutex> lock(mutex_);
    initializedAtMs_ = nowMs();
    state_ = EngineState::STANDBY;
}

void StateManager::reset() {
    std::lock_guard<std::mutex> lock(mutex_);
    state_ = EngineState::STANDBY;
}

} // namespace vgl
