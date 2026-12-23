using UnityEngine;

namespace DERON
{
    public class DeronWeapon : MonoBehaviour
    {
        public Camera aimCamera;
        public float damage = 35f;
        public float range = 120f;
        public float fireRate = .18f;
        public int magazineSize = 30;
        public int ammoInMagazine = 30;
        public int reserveAmmo = 120;
        float nextFire;

        public void Fire()
        {
            if (Time.time < nextFire || ammoInMagazine <= 0) return;
            nextFire = Time.time + fireRate;
            ammoInMagazine--;
            if (aimCamera == null) aimCamera = Camera.main;
            if (aimCamera == null) return;

            if (Physics.Raycast(aimCamera.transform.position, aimCamera.transform.forward,
                out RaycastHit hit, range))
            {
                DeronEnemyAI enemy = hit.collider.GetComponentInParent<DeronEnemyAI>();
                if (enemy != null) enemy.TakeDamage(damage);
            }
        }

        void Update()
        {
            if (Input.GetMouseButton(0)) Fire();
            if (Input.GetKeyDown(KeyCode.R)) Reload();
        }

        public void Reload()
        {
            int needed = magazineSize - ammoInMagazine;
            int amount = Mathf.Min(needed, reserveAmmo);
            ammoInMagazine += amount;
            reserveAmmo -= amount;
        }
    }
}