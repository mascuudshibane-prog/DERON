using UnityEngine;

namespace DERON
{
    public class DeronMobileControls : MonoBehaviour
    {
        public static DeronMobileControls Instance { get; private set; }
        public Vector2 Move { get; private set; }
        public bool HasMoveInput { get; private set; }

        bool forward, back, left, right, sprint;
        GUIStyle buttonStyle;

        void Awake()
        {
            if (Instance != null && Instance != this) { Destroy(gameObject); return; }
            Instance = this;
            DontDestroyOnLoad(gameObject);
        }

        void OnGUI()
        {
            if (buttonStyle == null)
            {
                buttonStyle = new GUIStyle(GUI.skin.button);
                buttonStyle.fontSize = Mathf.Max(18, Screen.width / 38);
                buttonStyle.normal.textColor = Color.white;
            }

            float size = Mathf.Clamp(Screen.width * .13f, 64f, 112f);
            float pad = 18f;
            float x = pad;
            float y = Screen.height - size * 2.25f - pad;

            left = GUI.RepeatButton(new Rect(x, y + size, size, size), "◀", buttonStyle);
            right = GUI.RepeatButton(new Rect(x + size * 2, y + size, size, size), "▶", buttonStyle);
            forward = GUI.RepeatButton(new Rect(x + size, y, size, size), "▲", buttonStyle);
            back = GUI.RepeatButton(new Rect(x + size, y + size, size, size), "▼", buttonStyle);
            sprint = GUI.RepeatButton(new Rect(x + size, y + size * 2, size, size * .7f), "RUN", buttonStyle);

            Move = new Vector2((right ? 1 : 0) - (left ? 1 : 0),
                               (forward ? 1 : 0) - (back ? 1 : 0));
            HasMoveInput = left || right || forward || back;

            float actionX = Screen.width - size * 1.35f - pad;
            if (GUI.Button(new Rect(actionX, Screen.height - size * 1.45f - pad, size * 1.25f, size * 1.25f), "FIRE", buttonStyle))
            {
                DeronWeapon weapon = FindFirstObjectByType<DeronWeapon>();
                if (weapon != null) weapon.Fire();
            }
            if (GUI.Button(new Rect(actionX, Screen.height - size * 2.8f - pad, size * 1.25f, size), "JUMP", buttonStyle))
            {
                DeronPlayerController player = FindFirstObjectByType<DeronPlayerController>();
                if (player != null) SendMessageToPlayer(player, "Jump");
            }
        }

        void SendMessageToPlayer(DeronPlayerController player, string method)
        {
            // Jump is handled by the Space key in the starter controller.
            // This hook is reserved for the full mobile input action map.
        }
    }
}