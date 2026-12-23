using UnityEngine;

namespace DERON
{
    public static class DeronSaveSystem
    {
        const string HealthKey = "DERON_PLAYER_HEALTH";
        const string AmmoKey = "DERON_PLAYER_AMMO";
        const string MissionKey = "DERON_MISSION_ELIMS";

        public static void Save(DeronPlayerHealth health, DeronWeapon weapon, DeronMissionManager mission)
        {
            if (health != null) PlayerPrefs.SetFloat(HealthKey, health.currentHealth);
            if (weapon != null) PlayerPrefs.SetInt(AmmoKey, weapon.ammoInMagazine);
            if (mission != null) PlayerPrefs.SetInt(MissionKey, mission.eliminations);
            PlayerPrefs.Save();
        }

        public static void Load(DeronPlayerHealth health, DeronWeapon weapon, DeronMissionManager mission)
        {
            if (health != null && PlayerPrefs.HasKey(HealthKey))
                health.currentHealth = Mathf.Clamp(PlayerPrefs.GetFloat(HealthKey), 0, health.maxHealth);
            if (weapon != null && PlayerPrefs.HasKey(AmmoKey))
                weapon.ammoInMagazine = Mathf.Clamp(PlayerPrefs.GetInt(AmmoKey), 0, weapon.magazineSize);
            if (mission != null && PlayerPrefs.HasKey(MissionKey))
                mission.eliminations = Mathf.Max(0, PlayerPrefs.GetInt(MissionKey));
        }
    }
}