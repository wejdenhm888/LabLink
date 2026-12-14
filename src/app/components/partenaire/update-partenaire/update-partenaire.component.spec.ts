import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UpdatePartenaireComponent } from './update-partenaire.component';

describe('UpdatePartenaireComponent', () => {
  let component: UpdatePartenaireComponent;
  let fixture: ComponentFixture<UpdatePartenaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UpdatePartenaireComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(UpdatePartenaireComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
