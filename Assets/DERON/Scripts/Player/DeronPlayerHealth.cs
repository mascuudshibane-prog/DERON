using UnityEngine;
using UnityEngine.SceneManagement;

namespace DERON
{
    public class DeronPlayerHealth : MonoBehaviour
    {
        public float maxHealth = 100f;
        public float currentHealth = 100f;
        public bool IsDead { get; private set; }

        void Awake() { currentHealth = maxHealth; }

        public void TakeDamage(float amount)
        {
            if (IsDead || amount <= 0) return;
            currentHealth = Mathf.Max(0, currentHealth - amount);
            if (currentHealth <= 0) Die();
        }

        public void Heal(float amount)
        {
            if (IsDead || amount <= 0) return;
            currentHealth = Mathf.Min(maxHealth, currentHealth + amount);
        }

        void Die()
        {
            IsDead = true;
            Time.timeScale = 0f;
            Debug.Log("DERON player down. Restart the scene to retry.");
        }

        public void RestartMission()
        {
            Time.timeScale = 1f;
            SceneManager.LoadScene(SceneManager.GetActiveScene().buildIndex);
        }
    }
}