#pragma once

#include "config_manager.hpp"
#include "feature_manager.hpp"
#include "logger.hpp"
#include "state_manager.hpp"

#include <string>

namespace vgl {

/**
 * Orchestrates all bundled in-process C++ demo engine modules.
 */
class CoreEngine {
public:
    static CoreEngine& instance();

    bool initialize();
    bool isInitialized() const;
    std::string getEngineVersion() const;
    std::string getArchitecture() const;
    std::string getStatusSnapshot() const;

    bool setFeatureEnabled(const std::string& id, bool enabled);
    std::string getFeaturesSerialized() const;

    void setConfig(const std::string& key, const std::string& value);
    std::string getConfig(const std::string& key, const std::string& fallback) const;
    std::string getAllConfigSerialized() const;
    void resetConfigDefaults();

    void onToggleActivation(bool permissionsGranted);
    void onReturnFromContactActivity();

    std::string getLogsSerialized() const;
    void appendLog(const std::string& level, const std::string& tag, const std::string& message);
    void clearLogs();

private:
    CoreEngine();

    Logger logger_;
    StateManager stateManager_;
    ConfigManager configManager_;
    FeatureManager featureManager_;
    bool initialized_;
};

} // namespace vgl
