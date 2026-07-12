export async function loadSkillCatalog() {
  const response = await fetch(`${import.meta.env.BASE_URL}internship_skills.json`);
  if (!response.ok) {
    throw new Error('Failed to load internship skill catalog');
  }

  const data = await response.json();
  const categories = Array.isArray(data?.categories)
    ? data.categories.map((category) => ({
        id: category.id,
        label: category.label,
        skills: Array.isArray(category.skills)
          ? category.skills.map((skill) => ({
              id: skill.id,
              label: skill.label,
              aliases: Array.isArray(skill.aliases) ? skill.aliases : [],
            }))
          : [],
      }))
    : [];

  const flatSkills = categories.flatMap((category) =>
    category.skills.map((skill) => ({
      ...skill,
      categoryId: category.id,
      categoryLabel: category.label,
    }))
  );

  return { categories, flatSkills };
}
