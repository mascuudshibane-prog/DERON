using UnityEngine;

namespace DERON
{
    [RequireComponent(typeof(CharacterController))]
    public class DeronEnemyAI : MonoBehaviour
    {
        public float health = 100f;
        public float detectionRange = 24f;
        public float attackRange = 13f;
        public float moveSpeed = 2.6f;
        public float attackDamage = 8f;
        public float attackCooldown = 1.4f;
        Transform target;
        CharacterController controller;
        float nextAttack;

        void Start()
        {
            controller = GetComponent<CharacterController>();
            GameObject player = GameObject.FindGameObjectWithTag("Player");
            if (player != null) target = player.transform;
        }

        void Update()
        {
            if (target == null) return;
            Vector3 delta = target.position - transform.position;
            delta.y = 0;
            float distance = delta.magnitude;
            if (distance > detectionRange) return;

            if (delta.sqrMagnitude > .1f)
                transform.rotation = Quaternion.Slerp(transform.rotation,
                    Quaternion.LookRotation(delta), 6f * Time.deltaTime);

            if (distance > attackRange)
                controller.SimpleMove(delta.normalized * moveSpeed);
            else if (Time.time >= nextAttack)
            {
                nextAttack = Time.time + attackCooldown;
                DeronPlayerHealth health = target.GetComponent<DeronPlayerHealth>();
                if (health != null) health.TakeDamage(attackDamage);
            }
        }

        public void TakeDamage(float amount)
        {
            health -= amount;
            if (health <= 0)
            {
                if (DeronMissionManager.Instance != null) DeronMissionManager.Instance.RegisterElimination();
                Destroy(gameObject);
            }
        }
    }
}