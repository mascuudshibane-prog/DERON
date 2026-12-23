using UnityEngine;

namespace DERON
{
    public class DeronHUD : MonoBehaviour
    {
        GUIStyle titleStyle, infoStyle;
        DeronPlayerHealth health;
        DeronWeapon weapon;
        DeronMissionManager mission;

        void Start()
        {
            health = FindFirstObjectByType<DeronPlayerHealth>();
            weapon = FindFirstObjectByType<DeronWeapon>();
            mission = FindFirstObjectByType<DeronMissionManager>();
        }

        void OnGUI()
        {
            if (titleStyle == null)
            {
                titleStyle = new GUIStyle(GUI.skin.label) { fontSize = Mathf.Max(18, Screen.width / 42), fontStyle = FontStyle.Bold };
                titleStyle.normal.textColor = Color.white;
                infoStyle = new GUIStyle(titleStyle) { fontSize = Mathf.Max(14, Screen.width / 55) };
            }

            GUI.color = new Color(0, 0, 0, .58f);
            GUI.Box(new Rect(14, 14, 280, 106), GUIContent.none);
            GUI.color = Color.white;
            GUI.Label(new Rect(28, 22, 250, 30), "DERON  |  FIELD OPS", titleStyle);
            GUI.Label(new Rect(28, 55, 250, 24), "HEALTH  " + (health ? Mathf.CeilToInt(health.currentHealth) : 100), infoStyle);
            GUI.Label(new Rect(28, 81, 250, 24), "AMMO  " + (weapon ? weapon.ammoInMagazine + " / " + weapon.reserveAmmo : "30 / 120"), infoStyle);

            if (mission != null)
            {
                GUI.color = new Color(0, 0, 0, .58f);
                GUI.Box(new Rect(Screen.width * .5f - 170, 14, 340, 72), GUIContent.none);
                GUI.color = Color.white;
                GUI.Label(new Rect(Screen.width * .5f - 155, 20, 310, 28), mission.missionTitle, titleStyle);
                GUI.Label(new Rect(Screen.width * .5f - 155, 49, 310, 26),
                    mission.objective + " (" + mission.eliminations + "/" + mission.requiredEliminations + ")", infoStyle);
            }
        }
    }
}