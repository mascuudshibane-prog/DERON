using UnityEngine;

namespace DERON
{
    public class DeronMissionManager : MonoBehaviour
    {
        public static DeronMissionManager Instance { get; private set; }
        public string missionTitle = "Secure the Outpost";
        [TextArea] public string objective = "Eliminate hostile forces in the marked area.";
        public int requiredEliminations = 5;
        public int eliminations;
        public bool IsComplete { get; private set; }

        void Awake()
        {
            if (Instance != null && Instance != this) { Destroy(gameObject); return; }
            Instance = this;
        }

        public void RegisterElimination()
        {
            if (IsComplete) return;
            eliminations++;
            if (eliminations >= requiredEliminations)
            {
                IsComplete = true;
                objective = "Mission complete. Return to the extraction point.";
                Debug.Log("DERON mission complete.");
            }
        }
    }
}