using UnityEngine;

namespace DERON
{
    [RequireComponent(typeof(CharacterController))]
    public class DeronPlayerController : MonoBehaviour
    {
        [Header("Movement")]
        public float moveSpeed = 5.5f;
        public float sprintSpeed = 8f;
        public float jumpHeight = 1.2f;
        public float gravity = -22f;
        public Transform cameraPivot;
        public float mouseSensitivity = 2f;

        CharacterController controller;
        Vector3 verticalVelocity;
        float yaw;
        float pitch = 12f;

        void Awake()
        {
            controller = GetComponent<CharacterController>();
            yaw = transform.eulerAngles.y;
            if (cameraPivot == null && Camera.main != null)
                cameraPivot = Camera.main.transform.parent;
        }

        void Update()
        {
            if (DeronMobileControls.Instance != null &&
                DeronMobileControls.Instance.HasMoveInput)
            {
                Vector2 touchMove = DeronMobileControls.Instance.Move;
                Move(touchMove);
            }
            else
            {
                Move(new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical")));
            }

            if (Input.GetKeyDown(KeyCode.Space) && controller.isGrounded) Jump();

            if (controller.isGrounded && verticalVelocity.y < 0)
                verticalVelocity.y = -2f;

            verticalVelocity.y += gravity * Time.deltaTime;
            controller.Move(verticalVelocity * Time.deltaTime);

            if (cameraPivot != null)
            {
                if (Input.GetMouseButton(1))
                {
                    yaw += Input.GetAxis("Mouse X") * mouseSensitivity * 3f;
                    pitch -= Input.GetAxis("Mouse Y") * mouseSensitivity * 3f;
                    pitch = Mathf.Clamp(pitch, -15f, 65f);
                }
                transform.rotation = Quaternion.Euler(0, yaw, 0);
                cameraPivot.rotation = Quaternion.Euler(pitch, yaw, 0);
            }
        }

        public void Jump()
        {
            if (controller.isGrounded)
                verticalVelocity.y = Mathf.Sqrt(jumpHeight * -2f * gravity);
        }

        void Move(Vector2 input)
        {
            input = Vector2.ClampMagnitude(input, 1f);
            bool touchSprint = DeronMobileControls.Instance != null && DeronMobileControls.Instance.Sprint;
            float speed = (Input.GetKey(KeyCode.LeftShift) || touchSprint) ? sprintSpeed : moveSpeed;
            Vector3 direction = transform.right * input.x + transform.forward * input.y;
            controller.Move(direction * speed * Time.deltaTime);
        }
    }
}