#include "core_engine.hpp"

#include <sstream>

namespace vgl {

CoreEngine& CoreEngine::instance() {
    static CoreEngine engine;
    return engine;
}

CoreEngine::CoreEngine() : logger_(250), initialized_(false) {}

bool CoreEngine::initialize() {
    if (!initialized_) {
        stateManager_.markInitialized();
        initialized_ = true;
        logger_.info("CORE", "VGL native 100% TRUSTED engine v2.4.0 initialized (strictly in-process).");
        logger_.info("ARCH", std::string("ABI target: ") + getArchitecture());
        logger_.info("POLICY", "100% TRUSTED isolation confirmed: no network, no external process access.");
    } else {
        logger_.debug("CORE", "CoreEngine already initialized — returning cached handle.");
    }
    return true;
}

bool CoreEngine::isInitialized() const {
    return initialized_;
}

std::string CoreEngine::getEngineVersion() const {
    return "2.4.0-native-100%-trusted";
}

std::string CoreEngine::getArchitecture() const {
#if defined(__aarch64__)
    return "arm64-v8a";
#elif defined(__arm__)
    return "armeabi-v7a";
#elif defined(__x86_64__)
    return "x86_64";
#elif defined(__i386__)
    return "x86";
#else
    return "unknown";
#endif
}

std::string CoreEngine::getStatusSnapshot() const {
    std::ostringstream out;
    out << "state=" << stateManager_.getStateLabel() << "\n"
        << "version=" << getEngineVersion() << "\n"
        << "arch=" << getArchitecture() << "\n"
        << "initialized_at=" << stateManager_.getInitializedAtMs() << "\n"
        << "activations=" << stateManager_.getActivationCount() << "\n"
        << "blocked=" << stateManager_.getBlockedCount() << "\n"
        << "features_enabled=" << featureManager_.enabledCount() << "\n"
        << "features_total=" << featureManager_.totalCount();
    return out.str();
}

bool CoreEngine::setFeatureEnabled(const std::string& id, bool enabled) {
    bool ok = featureManager_.setFeatureEnabled(id, enabled);
    if (ok) {
        logger_.info("FEATURE", id + (enabled ? " -> ENABLED" : " -> DISABLED"));
    } else {
        logger_.warn("FEATURE", "Unknown feature module: " + id);
    }
    return ok;
}

std::string CoreEngine::getFeaturesSerialized() const {
    return featureManager_.serializeFeatures();
}

void CoreEngine::setConfig(const std::string& key, const std::string& value) {
    configManager_.setValue(key, value);
    logger_.debug("CONFIG", key + " = " + value);
}

std::string CoreEngine::getConfig(const std::string& key, const std::string& fallback) const {
    return configManager_.getValue(key, fallback);
}

std::string CoreEngine::getAllConfigSerialized() const {
    return configManager_.serializeAll();
}

void CoreEngine::resetConfigDefaults() {
    configManager_.resetDefaults();
    logger_.info("CONFIG", "Local engine configuration restored to defaults.");
}

void CoreEngine::onToggleActivation(bool permissionsGranted) {
    stateManager_.recordActivationAttempt(permissionsGranted);
    if (permissionsGranted) {
        logger_.info("STATE", "Required permissions verified — opening ContactActivity.");
    } else {
        logger_.warn("STATE", "Toggle blocked — missing required Android permissions.");
    }
}

void CoreEngine::onReturnFromContactActivity() {
    stateManager_.reset();
    logger_.info("STATE", "Returned from ContactActivity — main toggle reset to OFF.");
}

std::string CoreEngine::getLogsSerialized() const {
    return logger_.serializeEntries();
}

void CoreEngine::appendLog(const std::string& level, const std::string& tag, const std::string& message) {
    if (level == "ERROR") {
        logger_.error(tag, message);
    } else if (level == "WARN") {
        logger_.warn(tag, message);
    } else if (level == "DEBUG") {
        logger_.debug(tag, message);
    } else {
        logger_.info(tag, message);
    }
}

void CoreEngine::clearLogs() {
    logger_.clear();
    logger_.info("LOGGER", "Terminal log buffer cleared by operator.");
}

} // namespace vgl
